// Node.js 22。仅用于本地演示库；会创建测试用户、器材和借还历史。
import assert from 'node:assert/strict'
import { randomUUID } from 'node:crypto'

const base = process.env.KIT_TEST_BASE || 'http://127.0.0.1:8080/api'
if (!['127.0.0.1', 'localhost'].includes(new URL(base).hostname)) throw Error('仅支持本机演示')
const tag = randomUUID().slice(0, 8)
const tomorrow = new Date(Date.now() + 7 * 86400000).toISOString().slice(0, 10)
let checks = 0

async function call(method, path, token, data, status = 200, binary = false) {
  const headers = token ? {Authorization: 'Bearer ' + token} : {}
  let body = data
  if (data && !(data instanceof FormData)) {
    headers['Content-Type'] = 'application/json'
    body = JSON.stringify(data)
  }
  const res = await fetch(base + path, {method, headers, body, signal: AbortSignal.timeout(20000)})
  if (![status].flat().includes(res.status)) {
    throw Error(method + ' ' + path + ' HTTP ' + res.status + ' ' + (await res.text()).slice(0,200))
  }
  checks++
  if (binary) return res
  const payload = await res.json()
  assert.equal(payload.code, res.status)
  return res.status === 200 ? payload.data : res.status
}
const login = async (username, password) => (await call('POST', '/auth/login', null, {username,password})).token
const info = { username: 'user_'+tag, name: '测试同学', password: 'Example8!', role: 1 }
const admin = await login('admin','Admin123!')
const other = await login('student2','Student123!')
await call('GET','/equipment',null,null,401)
await call('POST','/auth/register',null,{...info,username:'x'},400)
const created = await call('POST','/auth/register',null,info)
assert.equal(created.role,0)
assert.ok(!('password' in created))
await call('POST','/auth/register',null,info,409)
let me = await login(info.username,info.password)
await call('GET','/users',me,null,403)
await call('PUT','/auth/me',me,{name:'器材借用人'})
assert.equal((await call('GET','/users?keyword='+info.username,admin)).total,1)
await call('PUT','/users/'+created.id+'/status',admin,{enabled:false})
await call('GET','/auth/me',me,null,401)
await call('PUT','/users/'+created.id+'/status',admin,{enabled:true})
me = await login(info.username,info.password)
console.log('注册、禁用、权限拦截通过')

const category = {name:'临时分类'+tag,description:'流程测试'}
await call('POST','/categories',me,category,403)
await call('POST','/categories',admin,category)
const cat = (await call('GET','/categories',me)).find(row=>row.name===category.name)
await call('PUT','/categories/'+cat.id,admin,{...category,description:'已修改'})
assert.equal((await call('GET','/categories/'+cat.id,me)).description,'已修改')
const item = {name:'检查相机',code:'QA-'+tag,total:1,categoryId:cat.id,location:'实验室',description:'功能验证'}
const temp = await call('POST','/equipment',admin,item)
await call('PUT','/equipment/'+temp.id,admin,{...item,total:2})
await call('DELETE','/categories/'+cat.id,admin,null,409)
await call('DELETE','/equipment/'+temp.id,admin)
await call('DELETE','/categories/'+cat.id,admin)
const gear = await call('POST','/equipment',admin,{...item,categoryId:1})
const result = await call('GET','/equipment?sort=available&order=asc&pageNum=1&pageSize=1&keyword='+tag,me)
assert.equal(result.list[0].id,gear.id)
assert.equal(result.total,1)
await call('GET','/equipment?pageSize=0',me,null,400)
console.log('分类、器材增删改查及筛选分页通过')

const png = Buffer.from('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNk+A8AAQUBAScY42YAAAAASUVORK5CYII=', 'base64')
function files(field, names, bytes = png) {
  const form = new FormData()
  for (const name of names) form.append(field, new Blob([bytes],{type:'image/png'}),name)
  return form
}
await call('POST','/auth/avatar',me,files('file',['bad.png'],Buffer.from('broken')),400)
const profile = await call('POST','/auth/avatar',me,files('file',['avatar.png']))
const image = await call('GET',profile.avatarUrl.slice(4),null,null,200,true)
assert.deepEqual(Buffer.from(await image.arrayBuffer()),png)
await call('POST','/equipment/'+gear.id+'/cover',admin,files('file',['cover.png']))
const req = {equipmentId:gear.id,quantity:1,purpose:'借还测试',dueDate:tomorrow}
await call('POST','/loans',me,{...req,quantity:0},400)
const draft = await call('POST','/loans',me,req)
const d = '/loans/'+draft.id
await call('PUT',d,me,{...req,purpose:'用途修改'})
await call('PUT',d,other,req,403)
await call('DELETE',d,other,null,403)
await call('POST',d+'/attachments',me,files('files',['good.png','bad.exe']),400)
assert.equal((await call('GET','/loans',me)).list[0].attachments.length,0)
await call('POST',d+'/attachments',me,files('files',['证明.png','凭据.png']))
const row = (await call('GET','/loans?pageSize=1&order=asc&sort=dueDate&keyword='+tag,me)).list[0]
assert.equal(row.user.id,created.id)
assert.equal(row.equipment.id,gear.id)
assert.equal(row.attachments.length,2)
const attachment = '/attachments/'+row.attachments[0].id
await call('GET',attachment,other,null,403)
const downloaded = await call('GET',attachment,admin,null,200,true)
assert.match(downloaded.headers.get('content-disposition'),/attachment/)
assert.deepEqual(Buffer.from(await downloaded.arrayBuffer()),png)
await call('DELETE',d,me)
await call('GET',attachment,admin,null,404)
console.log('头像、封面、多附件回滚、下载和越权检查通过')

const stock = async () => (await call('GET','/equipment/'+gear.id,me)).available
const paths = await Promise.all([0,1].map(async()=>'/loans/'+(await call('POST','/loans',me,req)).id))
await call('PUT',paths[0]+'/approve',me,{},403)
const outcomes = await Promise.all(paths.map(p=>call('PUT',p+'/approve',admin,{},[200,409])))
const success = outcomes.findIndex(result=>result.status==='BORROWED')
assert.notEqual(success,-1)
assert.equal(outcomes[1-success],409)
assert.equal(await stock(),0)
const loan = paths[success]
await call('PUT',loan+'/approve',admin,{},409)
await call('PUT',paths[1-success]+'/reject',admin,{remark:'暂无库存'})
await call('PUT',loan+'/requestReturn',me,{})
assert.equal(await stock(),0)
await call('PUT',loan+'/confirmReturn',admin,{})
await call('PUT',loan+'/confirmReturn',admin,{},409)
assert.equal(await stock(),1)
const exportRes = await call('GET','/loans/export?status=RETURNED',me,null,200,true)
assert.equal(Buffer.from(await exportRes.arrayBuffer()).subarray(0,2).toString(),'PK')
await call('POST','/auth/logout',me)
await call('GET','/auth/me',me,null,401)
console.log('并发审批、重复验收、库存恢复、Excel、注销通过。HTTP 检查数', checks)
