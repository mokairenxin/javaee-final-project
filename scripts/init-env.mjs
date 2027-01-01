import { randomBytes } from 'node:crypto'
import { writeFileSync } from 'node:fs'

const entries = ['DB_PASSWORD', 'MYSQL_ROOT_PASSWORD', 'JWT_SECRET']
const content = entries.map(key => key + '=' + randomBytes(32).toString('hex')).join('\n')
// 已有数据卷会继续使用初始口令，不覆盖现存配置。
writeFileSync(new URL('../.env', import.meta.url), content + '\n', {flag:'wx',mode:0o600})
console.log('已在仓库根目录生成 .env，请妥善保管，不要提交。')
