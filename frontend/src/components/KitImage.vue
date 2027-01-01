<script setup>
import { computed, ref } from 'vue'
const props = defineProps({ item: { type: Object, required: true } })
const broken = ref('')
const kind = computed(() => {
  const patterns = [
    [/相机|摄影机/, 'camera'], [/脚架/, 'tripod'], [/稳定器/, 'gimbal'],
    [/麦克|话筒/, 'mic'], [/录音/, 'recorder'], [/投影/, 'projector'],
    [/翻页/, 'pointer'], [/数位|平板/, 'tablet'], [/篮球/, 'basketball'],
    [/球拍/, 'racket'], [/帐篷/, 'tent'], [/排球/, 'volley']
  ]
  return patterns.find(([test]) => test.test(props.item.name))?.[1] || 'box'
})
</script>
<template>
  <div :class="['picture', kind]">
    <img v-if="item.coverUrl && item.coverUrl !== broken" :src="item.coverUrl" :alt="item.name" @error="broken = item.coverUrl">
    <svg v-else viewBox="0 0 220 136" fill="none" stroke="#24332e" stroke-width="3.5" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
      <ellipse cx="111" cy="121" rx="61" ry="5" fill="#2b352f" opacity=".105" stroke="none"/>
      <g v-if="kind === 'camera'" transform="rotate(-9 110 68)">
        <rect x="42" y="30" width="28" height="11" rx="3" fill="#e96032"/>
        <path d="M48 39h43l8-13h36l10 13h31q8 0 8 8v50q0 8-8 8H47q-9 0-9-8V47q0-8 10-8" fill="#344841"/>
        <path d="M38 59V47q0-8 10-8h43l8-13h36l10 13h31q8 0 8 8v12Z" fill="#fff8e7"/>
        <rect x="38" y="57" width="33" height="48" rx="7" fill="#24332e"/>
        <path d="M105 34h22" stroke-width="5"/><circle cx="167" cy="49" r="3" fill="#ed5622" stroke="none"/>
        <circle cx="118" cy="76" r="40" fill="#fff8e7"/><circle cx="118" cy="76" r="34" fill="#405751"/>
        <circle cx="118" cy="76" r="24" fill="#53887a" stroke-width="7"/>
        <circle cx="118" cy="76" r="13" fill="#233f37"/><circle cx="127" cy="66" r="6" fill="#fff8e7" stroke="none"/>
      </g>
      <g v-else-if="kind === 'tripod'">
        <path d="M109 42 61 117M110 39v77m1-75 48 76" stroke-width="8"/>
        <path d="M92 71 69 108m41-33v31m17-35 24 37" stroke="#fbf2d6" stroke-width="2"/>
        <path d="M99 28h22v26H99z" fill="#5f9785"/><path d="M94 23h33m-17 3v-7m-5 14L62 52" stroke-width="7"/>
        <path d="M77 46 54 56" stroke-width="10"/><rect x="97" y="45" width="26" height="9" rx="2" fill="#f6692d"/>
      </g>
      <g v-else-if="kind === 'gimbal'" transform="rotate(13 110 68)">
        <path d="M110 96V68h30V33" stroke-width="14"/><path d="M110 96V68h30V33" stroke-width="7" stroke="#77978c"/>
        <rect x="75" y="19" width="65" height="33" rx="6" fill="#fff5db"/>
        <circle cx="86" cy="30" r="5" fill="#405751"/><circle cx="140" cy="35" r="12" fill="#f66837"/>
        <rect x="97" y="61" width="27" height="61" rx="8" fill="#405751"/>
        <circle cx="110" cy="75" r="6" fill="#fff5db"/><path d="M110 90v4" stroke="#f66837"/>
      </g>
      <g v-else-if="kind === 'mic'" transform="rotate(-8 110 68)">
        <g v-for="x in [56,116]" :key="x" :transform="'translate('+x+' 0)'">
          <rect x="13" y="21" width="22" height="28" rx="8" fill="#596c66"/>
          <rect x="0" y="39" width="50" height="70" rx="10" fill="#384844"/>
          <path d="M8 82h34v17H8z" fill="#98b1a2"/><circle cx="24" cy="58" r="8" fill="#fb7143"/>
          <path d="M18 28h11" stroke="#cddab9" stroke-width="2"/>
        </g>
      </g>
      <g v-else-if="kind === 'recorder' || kind === 'pointer'" transform="rotate(24 110 68)">
        <rect x="89" y="14" width="42" height="108" rx="14" fill="#43574f"/>
        <g v-if="kind === 'recorder'">
          <path d="M99 23h22M99 29h22M99 35h22" stroke="#9cafa3" stroke-width="2"/>
          <path d="M95 44h30v26H95z" fill="#bde4dc"/><path d="M100 58h4l3-6 4 11 5-9 3 4h3" stroke-width="2"/>
        </g>
        <path v-else d="M104 45l6-6 6 6m-12 11 6 6 6-6" stroke="#fff"/>
        <circle cx="110" cy="88" r="10" fill="#f8733f"/>
      </g>
      <g v-else-if="kind === 'projector'" transform="rotate(-6 110 66)">
        <path d="M33 63 60 31h111l16 33" fill="#e5d9bd"/><rect x="33" y="59" width="154" height="44" rx="9" fill="#fff9ed"/>
        <path v-for="x in 9" :key="x" :d="'M'+(42+x*6)+' 72v18'" stroke-width="3"/>
        <circle cx="146" cy="79" r="29" fill="#3e574e"/><circle cx="146" cy="79" r="19" fill="#73aea1"/>
        <circle cx="152" cy="73" r="5" fill="#fff" stroke="none"/><path d="M78 44h10" stroke="#f46828" stroke-width="5"/>
      </g>
      <g v-else-if="kind === 'tablet'" transform="rotate(-10 110 67)">
        <rect x="42" y="24" width="136" height="84" fill="#405751" rx="7"/>
        <rect x="65" y="30" width="105" height="70" fill="#fff4dc" rx="3"/>
        <path d="M54 45v6m0 9v6m0 9v6" stroke="#91a89e"/>
        <path d="M78 80q40-60 38-15t40-13" stroke="#ee673c" stroke-width="5"/>
        <path d="m117 86 9-17 59-47 7 8-60 49z" fill="#f7bb46"/>
      </g>
      <g v-else-if="kind === 'basketball'" transform="translate(110 67) rotate(-18)">
        <circle r="52" fill="#ed6b39"/>
        <path d="M-50-13Q-10 3 50 13M-7-51Q-18-1 9 51M-40-33Q10-3-28 43M25-46Q-22-6 39 33"/>
        <path d="M7-44Q27-41 36-26" stroke="#ffad7b"/>
      </g>
      <g v-else-if="kind === 'racket'" transform="rotate(34 110 70)">
        <ellipse cx="110" cy="44" rx="28" ry="36" fill="#fef9e9"/>
        <path d="M110 80v46" stroke-width="5"/><path d="M110 105v24" stroke-width="10"/>
        <path d="M110 106v21" stroke-width="5" stroke="#f36e40"/>
        <path d="M110 9v71m-9-68v64m18-64v64m9-57v51M92 19v51m-2-49h40M85 32h50M83 44h54M85 56h50M90 67h40" stroke-width="1.4"/>
        <path d="M49 79l9-23 26 24-21 12z" fill="#fff"/><circle cx="57" cy="86" r="9" fill="#f6b24a"/>
      </g>
      <g v-else-if="kind === 'tent'">
        <path d="m24 106 57-78 59 6 60 73-69 10z" fill="#69a690"/>
        <path d="m24 106 57-78 50 89z" fill="#fcaf54"/><path d="m54 109 27-51 21 55" fill="#34473f"/>
        <path d="m70 14 61 103m-40-103-67 92m123 9-14-28 27-4 17 28"/>
      </g>
      <g v-else-if="kind === 'volley'" transform="translate(110 67) rotate(15)">
        <circle r="52" fill="#fff9e8"/>
        <g v-for="angle in [0,120,240]" :key="angle" :transform="'rotate(' + angle + ')'">
          <path d="M0 0Q-10-29 13-50Q43-42 49-17Q16-36 0 0" :fill="angle === 120 ? '#438b85' : '#f7bc52'"/>
          <path d="M-19-48Q-40-13-14 16" stroke-width="2.2"/>
        </g>
      </g>
      <g v-else>
        <path d="m52 47 58-28 58 28v48l-58 28-58-28z" fill="#e49c58"/>
        <path d="m52 47 58 28 58-28-58-28z" fill="#fbd6a0"/><path d="M110 76v47m-29-90 58 28v15"/>
      </g>
    </svg>
  </div>
</template>
<style scoped>
.picture { display: grid; place-items: center; background: #f6ecda; overflow: hidden; }
.picture img { display: block; width:100%; height:100%; min-height: 0; object-fit: cover; }
.picture svg { width: 100%; height: 100%; min-height: 0; }
.tripod,.tablet,.volley { background: #e1ebef; }
.mic,.tent,.camera { background: #e3efe5; }
.gimbal,.basketball,.pointer { background: #f9e6d9; }
.recorder,.racket { background: #ede8f3; }
</style>
