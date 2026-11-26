<template>
  <main ref="screen" class="workshop-display" :class="{ 'display-compact': compact }">
    <header class="display-header">
      <div class="display-brand"><div class="brand-mark">58<span>WORKSHOP</span></div><div><p class="display-eyebrow">58 创新创业工坊 <span>/</span> OPERATIONS OVERVIEW</p><h1>工坊资源运行看板</h1></div></div>
      <div class="display-header-right">
        <div class="display-clock"><time>{{ currentTime }}</time><span>{{ currentDate }}</span></div>
        <div class="display-controls">
          <button aria-label="返回资源总览" title="返回资源总览" @click="leave"><Back /></button>
          <button :aria-label="rotating ? '暂停轮播' : '继续轮播'" :title="rotating ? '暂停轮播' : '继续轮播'" :aria-pressed="!rotating" @click="rotating = !rotating"><component :is="rotating ? VideoPause : VideoPlay" /></button>
          <button aria-label="刷新大屏数据" title="刷新数据" :disabled="loading" @click="refresh"><Refresh :class="{ 'refresh-spinning': loading }" /></button>
          <button :aria-label="fullscreen ? '退出全屏' : '进入全屏'" :title="fullscreen ? '退出全屏' : '进入全屏'" @click="toggleFullscreen"><FullScreen /></button>
        </div>
      </div>
    </header>

    <section class="display-metrics" aria-label="工坊资源指标">
      <article v-for="metric in metrics" :key="metric.key" class="display-metric" :class="`metric-${metric.tone}`">
        <div class="metric-label"><span>{{ metric.label }}</span><component :is="metric.icon" /></div>
        <div class="metric-value"><strong>{{ metric.total ?? '—' }}</strong><span>{{ metric.unit }}</span><small>{{ metric.note }}</small></div>
        <div class="metric-detail"><span><i />{{ metric.availableLabel }} <b>{{ metric.available ?? '—' }}</b></span><span>{{ metric.caption }}</span></div>
      </article>
    </section>

    <div class="display-layout">
      <section class="display-panel display-rooms" aria-label="房间实时状态">
        <div class="display-panel-heading"><div><span class="panel-number">01</span><h2>房间实时状态</h2></div><span class="panel-subtitle">{{ data.rooms?.length ?? '—' }} 间房间 · 今日时间轴</span></div>
        <div class="room-display-legend"><span><i class="tone-mint" />空闲 {{ occupancyKnown ? roomCounts.available : '—' }}</span><span><i class="tone-blue" />占用 {{ occupancyKnown ? roomCounts.occupied : '—' }}</span><span><i class="tone-amber" />维护 / 停用 {{ data.rooms ? roomCounts.offline : '—' }}</span></div>
        <p v-if="data.rooms === null" class="display-empty">{{ loading && !checkedAt ? '正在读取房间…' : '房间信息暂不可用，自动重试中' }}</p>
        <p v-else-if="!data.rooms.length" class="display-empty">暂无房间资源</p>
        <div v-else class="display-room-grid">
          <article v-for="room in roomPage.items" :key="room.id" class="display-room-card" :class="`display-room-${room.overviewState}`">
            <div class="display-room-top"><span class="display-room-code">{{ room.roomNumber || '未编号' }}</span><span class="display-state"><i />{{ roomState(room) }}</span></div>
            <h3 :title="room.roomName">{{ room.roomName }}</h3>
            <p class="display-room-meta">{{ room.location || '位置未填写' }} <span>·</span> {{ room.capacity ?? '—' }} 人</p>
            <p class="display-room-availability">{{ roomAvailability(room) }}</p>
            <div class="display-day-track" :class="{ 'track-unknown': !occupancyKnown }" role="img" :aria-label="timelineDescription(room)">
              <span v-for="(interval, index) in room.timelines || []" :key="index" class="display-day-interval" :style="{ left: `${interval.left}%`, width: `${interval.width}%` }" />
              <i class="display-now-marker" :style="{ left: `${dayProgress}%` }" />
            </div>
            <div class="display-day-labels"><span>00:00</span><span>12:00</span><span>24:00</span></div>
          </article>
        </div>
        <div class="display-room-footer"><span>蓝色条为已占用时段，白线为当前时间</span><div v-if="roomPage.pages > 1" class="display-pagination" aria-label="房间展示分页"><button v-for="page in roomPage.pages" :key="page" :aria-label="`展示第 ${page} 页房间`" :aria-current="roomPage.page === page - 1 ? 'page' : undefined" :class="{ active: roomPage.page === page - 1 }" @click="roomIndex = page - 1">{{ String(page).padStart(2, '0') }}</button></div><span v-else>全部房间</span></div>
      </section>

      <div class="display-middle">
        <section class="display-panel display-equipment" aria-label="设备状态分布">
          <div class="display-panel-heading"><div><span class="panel-number">02</span><h2>设备状态</h2></div><span class="panel-subtitle">{{ data.equipment?.length ?? '—' }} 台</span></div>
          <div v-if="equipmentStates" class="equipment-display-body">
            <div class="display-donut" role="img" :aria-label="equipmentStates.map(item => `${item.label}${item.count}台`).join('，')">
              <svg viewBox="0 0 120 120" aria-hidden="true"><circle class="donut-track" cx="60" cy="60" r="49" /><circle v-for="part in donutSegments" :key="part.key" cx="60" cy="60" r="49" pathLength="100" :class="`stroke-${part.tone}`" :stroke-dasharray="`${part.share} ${100 - part.share}`" :stroke-dashoffset="-part.offset" /></svg>
              <div><strong>{{ equipmentAvailable }}</strong><span>当前可用 / 台</span></div>
            </div>
            <div class="display-equipment-legend"><div v-for="state in equipmentStates.filter(item => item.count > 0 || ['AVAILABLE', 'IN_USE'].includes(item.key))" :key="state.key"><span><i :class="`tone-${state.tone}`" />{{ state.label }}</span><b>{{ state.count }}</b></div></div>
          </div>
          <p v-else class="display-empty">{{ loading && !checkedAt ? '正在读取设备…' : '设备状态暂不可用' }}</p>
          <div class="equipment-display-bottom"><span>可用率 <strong>{{ equipmentRatio ?? '—' }}{{ equipmentRatio === null ? '' : '%' }}</strong></span><span>可用设备 / 设备总量</span></div>
        </section>

        <section class="display-panel display-workstations" aria-label="工位分配情况">
          <div class="display-panel-heading"><div><span class="panel-number">03</span><h2>工位分配</h2></div><span class="panel-subtitle">{{ data.workstations?.total ?? '—' }} 个</span></div>
          <template v-if="data.workstations">
            <div class="workstation-headline"><strong>{{ data.workstations.AVAILABLE }}</strong><div><span>个工位可用</span><p>{{ data.workstations.OCCUPIED }} 个已分配使用</p></div><Grid /></div>
            <div class="workstation-track" role="img" :aria-label="workstationStates.map(item => `${item.label}${item.count}个`).join('，')"><span v-for="state in workstationStates.filter(item => item.count)" :key="state.label" :class="`tone-${state.tone}`" :style="{ width: `${state.count / data.workstations.total * 100}%` }" /></div>
            <div class="workstation-legend"><span v-for="state in workstationStates.filter(item => item.count || item.tone === 'mint')" :key="state.label"><i :class="`tone-${state.tone}`" />{{ state.label }} <b>{{ state.count }}</b></span></div>
          </template>
          <p v-else class="display-empty">{{ loading && !checkedAt ? '正在读取工位…' : '工位分配信息暂不可用' }}</p>
          <p class="display-panel-note">维护与停用工位不计入可用数量</p>
        </section>
      </div>

      <div class="display-right">
        <section class="display-panel display-attention" aria-label="维护与库存预警">
          <div class="display-panel-heading"><div><span class="panel-number">04</span><h2>运行关注</h2></div><span class="attention-counter">{{ attention.length }} 类</span></div>
          <div v-if="attention.length" class="display-alert-list">
            <article v-for="item in attentionPage.items" :key="item.key" class="display-alert-item" :class="`alert-${item.tone}`"><div class="alert-icon"><Warning /></div><div class="alert-copy"><h3>{{ item.label }}</h3><p>{{ item.description }}</p></div><strong>{{ item.count }}<small>{{ item.unit }}</small></strong></article>
          </div>
          <div v-else class="display-quiet"><CircleCheck /><p>{{ loading && !checkedAt ? '正在检查资源状态' : problems.length ? '部分数据待恢复' : '当前资源状态正常' }}</p><span>{{ problems.length ? '数据恢复后继续检查' : '暂无维护、损坏或库存预警' }}</span></div>
          <div class="display-attention-footer"><span>维护 · 故障 · 库存</span><span v-if="attentionPage.pages > 1">{{ attentionPage.page + 1 }} / {{ attentionPage.pages }} {{ rotating ? '自动轮播' : '轮播已暂停' }}</span></div>
        </section>

        <section class="display-panel display-notice" aria-label="工坊公告">
          <div class="display-panel-heading"><div><span class="panel-number">05</span><h2>工坊公告</h2></div><Bell /></div>
          <template v-if="notice">
            <span class="display-notice-date"><b v-if="notice.priority === 'HIGH'">重要</b>{{ notice.publishTime ? formatDateTime(notice.publishTime) : '工坊通知' }}</span>
            <h3>{{ notice.title }}</h3><p class="display-notice-content">{{ notice.content }}</p>
            <div class="display-notice-footer"><span>公告摘要 · 完整内容见首页</span><span>{{ noticePage.page + 1 }} / {{ noticePage.pages }}</span></div>
          </template>
          <p v-else class="display-empty">{{ data.announcements === null ? loading && !checkedAt ? '正在读取公告…' : '公告暂不可用' : '暂无已发布公告' }}</p>
        </section>
      </div>
    </div>

    <footer class="display-statusbar" aria-live="polite"><div class="display-data-status" :class="{ 'status-warning': problems.length || !online }"><i /><span>{{ !online ? '网络已断开，恢复后自动重试' : problems.length ? `${problemText}未更新 · 自动重试中` : loading ? '正在更新资源状态' : checkedAt ? '数据连接正常' : '正在连接数据' }}</span></div><span v-if="fullscreenError" class="fullscreen-error">{{ fullscreenError }}</span><div class="display-update-info"><span>{{ checkedAt ? `${problems.length ? '最近检查' : '最近更新'} ${timeOnly(checkedAt)}` : '等待首次更新' }}</span><i /><span>30 秒自动刷新</span><i /><span>{{ rotating ? '20 秒自动翻页' : '轮播已暂停' }}</span></div></footer>
  </main>
</template>

<script setup>
import { computed, onMounted, onBeforeUnmount, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Back, Bell, Box, CircleCheck, FullScreen, Grid, House, Monitor, Refresh, VideoPause, VideoPlay, Warning } from '@element-plus/icons-vue'
import { useWorkshopDisplay } from '@/composables/useWorkshopDisplay'
import { buildRoomOverview, consumableOverview } from '@/utils/resourceOverview'
import { dayWindow, displayPage, roomDayTimeline, stateDistribution } from '@/utils/displayDashboard'
import { formatDateTime } from '@/utils/ux'

const router = useRouter()
const screen = ref()
const clock = ref(Date.now())
const { values: data, loading, checkedAt, problems, problemText, refresh } = useWorkshopDisplay(clock)
const compact = ref(window.innerHeight < 850)
const rotating = ref(!window.matchMedia('(prefers-reduced-motion: reduce)').matches)
const fullscreen = ref(false)
const fullscreenError = ref('')
const online = ref(navigator.onLine !== false)
const roomIndex = ref(0), attentionIndex = ref(0), noticeIndex = ref(0)
let tickTimer, lastTurn = Date.now()
const previousTitle = document.title
const timeOnly = value => new Date(value).toLocaleTimeString('zh-CN', { hour12: false, hour: '2-digit', minute: '2-digit', second: '2-digit' })
const currentTime = computed(() => timeOnly(clock.value))
const currentDate = computed(() => new Date(clock.value).toLocaleDateString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', weekday: 'long' }))
const occupancyKnown = computed(() => data.value.occupancy !== null && data.value.rooms !== null)
const rooms = computed(() => buildRoomOverview(data.value.rooms, data.value.occupancy, clock.value).map(room => ({ ...room, timelines: roomDayTimeline(room.id, data.value.occupancy, clock.value) })))
const roomCounts = computed(() => rooms.value.reduce((counts, room) => { counts[room.overviewState]++; return counts }, { available: 0, occupied: 0, offline: 0, unknown: 0 }))
const roomPage = computed(() => displayPage(rooms.value, roomIndex.value, compact.value ? 4 : 6))
const dayProgress = computed(() => { const { start, end } = dayWindow(clock.value); return (clock.value - start) / (end - start) * 100 })
const stock = computed(() => consumableOverview(data.value.consumables))
const equipmentStates = computed(() => stateDistribution(data.value.equipment, [
  { key: 'AVAILABLE', label: '可用', tone: 'mint' }, { key: 'IN_USE', label: '使用中', tone: 'blue' },
  { key: 'MAINTENANCE', label: '维护中', tone: 'amber' }, { key: 'DAMAGED', label: '损坏', tone: 'red' },
  { key: 'RETIRED', label: '已报废', tone: 'muted' }
]))
const equipmentAvailable = computed(() => equipmentStates.value?.find(item => item.key === 'AVAILABLE')?.count ?? null)
const equipmentRatio = computed(() => data.value.equipment?.length ? Math.round(equipmentAvailable.value / data.value.equipment.length * 100) : null)
const donutSegments = computed(() => {
  let offset = 0
  return equipmentStates.value?.filter(item => item.count).map(item => {
    const share = item.count / data.value.equipment.length * 100
    const result = { ...item, share, offset }; offset += share; return result
  }) || []
})
const workstationStates = computed(() => data.value.workstations ? [
  { label: '可用', tone: 'mint', count: data.value.workstations.AVAILABLE },
  { label: '已占用', tone: 'blue', count: data.value.workstations.OCCUPIED },
  { label: '维护 / 停用', tone: 'amber', count: data.value.workstations.MAINTENANCE + data.value.workstations.UNAVAILABLE },
  { label: '其他', tone: 'muted', count: data.value.workstations.other }
] : [])
const metrics = computed(() => [
  { key: 'rooms', label: '房间资源', total: data.value.rooms?.length, unit: '间', note: 'ROOMS', available: occupancyKnown.value ? roomCounts.value.available : null, availableLabel: '当前空闲', caption: occupancyKnown.value ? `${roomCounts.value.occupied} 间占用中` : '占用信息待更新', tone: 'mint', icon: House },
  { key: 'equipment', label: '设备资源', total: data.value.equipment?.length, unit: '台', note: 'EQUIPMENT', available: equipmentAvailable.value, availableLabel: '可用设备', caption: `${equipmentStates.value?.find(item => item.key === 'IN_USE')?.count ?? '—'} 台使用中`, tone: 'blue', icon: Monitor },
  { key: 'workstations', label: '工位资源', total: data.value.workstations?.total, unit: '个', note: 'WORKSTATIONS', available: data.value.workstations?.AVAILABLE, availableLabel: '可用工位', caption: `${data.value.workstations?.OCCUPIED ?? '—'} 个已占用`, tone: 'sky', icon: Grid },
  { key: 'stock', label: '耗材品种', total: stock.value?.total, unit: '种', note: 'SUPPLIES', available: stock.value ? stock.value.stocked + stock.value.low : null, availableLabel: '有库存可借', caption: `${stock.value?.empty ?? '—'} 种已缺货`, tone: 'amber', icon: Box }
])
const roomState = room => ({ available: '当前空闲', occupied: room.current?.status === 'PENDING' ? '待确认占用' : '使用中', offline: room.status === 'MAINTENANCE' ? '维护中' : '暂停开放', unknown: '占用未知' }[room.overviewState])
const shortTime = value => {
  const d = new Date(value), today = new Date(clock.value)
  return `${d.toDateString() === today.toDateString() ? '' : `${d.getMonth() + 1}/${d.getDate()} `}${d.toLocaleTimeString('zh-CN', { hour12: false, hour: '2-digit', minute: '2-digit' })}`
}
const roomAvailability = room => room.overviewState === 'offline' ? '暂不开放预约' : room.overviewState === 'unknown' ? '等待占用数据更新' : room.overviewState === 'occupied' ? `占用至 ${shortTime(room.blockedUntil)}` : room.next ? `空闲至 ${shortTime(room.next.startTime)}` : '未来 7 天暂无预约占用'
const timelineDescription = room => room.timelines === null ? '今日占用信息未知' : room.timelines.length ? `今日占用：${room.timelines.map(item => `${shortTime(item.start)}至${shortTime(item.end)}`).join('，')}` : '今日暂无预约占用'
const attention = computed(() => {
  const result = []
  const add = (key, count, label, description, unit, tone = 'amber') => { if (count) result.push({ key, count, label, description, unit, tone }) }
  add('damaged', equipmentStates.value?.find(item => item.key === 'DAMAGED')?.count, '设备损坏', '待检修后恢复使用', '台', 'red')
  add('empty', stock.value?.empty, '耗材缺货', '当前可用库存为零', '种', 'red')
  add('low', stock.value?.low, '耗材库存偏低', '已达到库存预警值', '种')
  add('equipment', equipmentStates.value?.find(item => item.key === 'MAINTENANCE')?.count, '设备维护中', '维护完成后恢复可用', '台')
  add('rooms', data.value.rooms ? roomCounts.value.offline : 0, '房间维护 / 停用', '暂停开放预约', '间')
  add('workstations', data.value.workstations ? data.value.workstations.MAINTENANCE + data.value.workstations.UNAVAILABLE : 0, '工位维护 / 停用', '暂不分配使用', '个')
  add('unknown', stock.value?.unknown, '耗材数量待核对', '当前库存信息不完整', '种', 'muted')
  return result
})
const attentionPage = computed(() => displayPage(attention.value, attentionIndex.value, 4))
const noticePage = computed(() => displayPage(data.value.announcements || [], noticeIndex.value, 1))
const notice = computed(() => noticePage.value.items[0])
const updateFullscreen = () => { fullscreen.value = document.fullscreenElement === screen.value }
const resize = () => { compact.value = window.innerHeight < 850 }
const updateOnline = () => { online.value = navigator.onLine !== false }
const toggleFullscreen = async () => {
  fullscreenError.value = ''
  try {
    if (document.fullscreenElement) await document.exitFullscreen()
    else if (screen.value?.requestFullscreen) await screen.value.requestFullscreen()
    else fullscreenError.value = '当前浏览器不支持全屏，可使用 F11'
  } catch { fullscreenError.value = '无法进入全屏，请尝试浏览器 F11' }
}
const leave = async () => {
  if (document.fullscreenElement === screen.value) await document.exitFullscreen().catch(() => {})
  router.push('/')
}
onMounted(() => {
  document.title = '工坊资源运行看板 · 58创新创业工坊'
  updateFullscreen()
  document.addEventListener('fullscreenchange', updateFullscreen)
  window.addEventListener('resize', resize)
  window.addEventListener('online', updateOnline)
  window.addEventListener('offline', updateOnline)
  tickTimer = setInterval(() => {
    clock.value = Date.now()
    if (!rotating.value || document.hidden) { lastTurn = clock.value; return }
    if (clock.value - lastTurn >= 20000) {
      roomIndex.value = (roomPage.value.page + 1) % roomPage.value.pages
      attentionIndex.value = (attentionPage.value.page + 1) % attentionPage.value.pages
      noticeIndex.value = (noticePage.value.page + 1) % noticePage.value.pages
      lastTurn = clock.value
    }
  }, 1000)
})
onBeforeUnmount(() => {
  document.title = previousTitle
  clearInterval(tickTimer)
  document.removeEventListener('fullscreenchange', updateFullscreen)
  window.removeEventListener('resize', resize)
  window.removeEventListener('online', updateOnline)
  window.removeEventListener('offline', updateOnline)
})
</script>

<style scoped>
.workshop-display { --wall-bg: #0c1422; --wall-panel: #141f30; --wall-line: #263449; --wall-text: #eef4fb; --wall-muted: #96a8be; --mint: #67dfbc; --blue: #659cf6; --amber: #edba69; --red: #ed8585; --sky: #79c7df; --muted: #7d8da3; height: 100dvh; min-height: 620px; padding: clamp(16px, 1.5vw, 54px); display: grid; grid-template-rows: auto auto minmax(0, 1fr) auto; gap: clamp(14px, 1.05vw, 36px); background: radial-gradient(ellipse at 40% 0%, #1b2c403b, transparent 55%), var(--wall-bg); color: var(--wall-text); overflow: hidden; color-scheme: dark; font-size: clamp(13px, .92vw, 30px); }
.workshop-display button { font: inherit; color: inherit; cursor: pointer; }
.workshop-display button:focus-visible { outline: 2px solid var(--amber); outline-offset: 4px; }
.workshop-display svg { width: 1.2em; height: 1.2em; flex-shrink: 0; }
.display-header { display: flex; align-items: center; justify-content: space-between; gap: 18px; padding-bottom: clamp(4px, .4vw, 16px); }
.display-brand { display: flex; align-items: center; gap: clamp(16px, 1.2vw, 40px); min-width: 0; }
.brand-mark { display: flex; flex-direction: column; align-items: center; justify-content: center; width: clamp(58px, 4.3vw, 150px); height: clamp(58px, 4.3vw, 150px); background: var(--amber); color: #182131; font-size: clamp(35px, 2.8vw, 100px); font-weight: 800; line-height: .95; letter-spacing: -2px; border-radius: 8px; }
.brand-mark span { font-size: .16em; font-weight: 750; letter-spacing: .8px; margin-top: .8em; }
.display-eyebrow { color: var(--wall-muted); font-size: .74em; letter-spacing: .12em; margin-bottom: .6em; }
.display-eyebrow span { margin: 0 .8em; color: #52647a; }
.display-brand h1 { font-size: clamp(25px, 1.9vw, 64px); font-weight: 600; letter-spacing: .11em; line-height: 1.25; }
.display-header-right { display: flex; align-items: center; gap: clamp(20px, 2vw, 70px); }
.display-clock { display: flex; flex-direction: column; align-items: flex-end; }
.display-clock time { font-size: clamp(27px, 2.1vw, 78px); font-weight: 500; letter-spacing: .035em; line-height: 1.15; font-variant-numeric: tabular-nums; }
.display-clock > span { color: var(--wall-muted); font-size: .78em; margin-top: .35em; letter-spacing: .1em; }
.display-controls { display: flex; gap: 8px; }
.display-controls button { width: clamp(34px, 2.5vw, 88px); height: clamp(34px, 2.5vw, 88px); display: grid; place-items: center; background: transparent; border: 1px solid var(--wall-line); border-radius: 6px; color: var(--wall-muted); }
.display-controls button:hover { background: #203148; color: #fff; border-color: #60718a; }
.display-controls button:disabled { cursor: wait; opacity: .5; }
.display-metrics { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: clamp(12px, 1.05vw, 36px); }
.display-metric { --accent: var(--mint); position: relative; overflow: hidden; border: 1px solid var(--wall-line); background: linear-gradient(120deg, #1b2a3c, #141f30 80%); border-radius: 9px; padding: clamp(12px, 1vw, 36px) clamp(16px, 1.2vw, 44px); }
.display-metric::before { content: ''; position: absolute; top: 0; left: 0; width: 4px; height: 100%; background: var(--accent); opacity: .8; }
.metric-blue { --accent: var(--blue); }.metric-sky { --accent: var(--sky); }.metric-amber { --accent: var(--amber); }
.metric-label { display: flex; justify-content: space-between; align-items: center; color: #b9c8d9; font-size: 1em; }
.metric-label svg { color: var(--accent); width: 1.35em; height: 1.35em; }
.metric-value { display: flex; align-items: baseline; gap: .6em; margin: .25em 0 .35em; }
.metric-value strong { font-size: clamp(38px, 3.25vw, 120px); line-height: 1.1; letter-spacing: -.035em; font-weight: 600; font-variant-numeric: tabular-nums; }
.metric-value > span { font-size: .85em; color: var(--wall-muted); }
.metric-value small { margin-left: auto; font-size: .57em; color: #667d98; letter-spacing: .06em; }
.metric-detail { display: flex; align-items: center; justify-content: space-between; gap: 8px; font-size: .78em; color: var(--wall-muted); white-space: nowrap; }
.metric-detail > span:first-child { display: flex; align-items: center; gap: .4em; color: #c3d2e2; }
.metric-detail i { width: .4em; height: .4em; border-radius: 50%; background: var(--accent); }
.metric-detail b { color: var(--accent); font-weight: 600; font-size: 1.15em; }
.display-layout { display: grid; grid-template-columns: minmax(0, 1.9fr) minmax(0, 1fr) minmax(0, 1fr); gap: clamp(12px, 1.05vw, 36px); min-height: 0; }
.display-panel { min-width: 0; min-height: 0; display: flex; flex-direction: column; border: 1px solid var(--wall-line); border-radius: 9px; background: var(--wall-panel); padding: clamp(14px, 1.1vw, 40px); overflow: hidden; }
.display-panel-heading { display: flex; justify-content: space-between; align-items: center; gap: 8px; flex-shrink: 0; margin-bottom: 1em; }
.display-panel-heading > div { display: flex; gap: .6em; align-items: center; min-width: 0; }
.panel-number { font-size: .7em; color: #7488a1; font-variant-numeric: tabular-nums; }
.display-panel-heading h2 { font-size: 1.12em; letter-spacing: .05em; font-weight: 550; white-space: nowrap; }
.panel-subtitle { font-size: .73em; color: var(--wall-muted); white-space: nowrap; }
.room-display-legend { display: flex; flex-wrap: wrap; gap: 1.4em; padding-bottom: 1em; color: var(--wall-muted); font-size: .76em; }
.room-display-legend > span, .display-equipment-legend span, .workstation-legend > span { display: inline-flex; align-items: center; gap: .5em; }
.room-display-legend i, .display-equipment-legend i, .workstation-legend i { width: .5em; height: .5em; border-radius: 50%; flex-shrink: 0; }
.display-room-grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); grid-template-rows: repeat(3, minmax(0, 1fr)); flex: 1; min-height: 0; gap: clamp(10px, .75vw, 28px); }
.display-room-card { --room-tone: var(--mint); min-width: 0; background: #192638; border: 1px solid #2a3b4e; border-radius: 7px; padding: clamp(10px, .8vw, 28px); display: flex; flex-direction: column; justify-content: center; position: relative; overflow: hidden; }
.display-room-occupied { --room-tone: var(--blue); border-color: #355984; background: linear-gradient(120deg, #1a2d47, #192638 75%); }
.display-room-offline { --room-tone: var(--amber); }.display-room-unknown { --room-tone: var(--muted); }
.display-room-top { display: flex; justify-content: space-between; gap: 8px; align-items: center; font-size: .68em; }
.display-room-code { color: #879bb3; letter-spacing: .08em; }
.display-state { display: inline-flex; align-items: center; gap: .4em; color: var(--room-tone); white-space: nowrap; }
.display-state i { width: .45em; height: .45em; border-radius: 50%; background: currentColor; }
.display-room-card h3 { margin-top: .32em; font-size: 1.23em; letter-spacing: .03em; font-weight: 550; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.display-room-meta { font-size: .68em; color: var(--wall-muted); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; margin-top: .4em; }
.display-room-meta > span { margin-inline: .4em; }
.display-room-availability { font-size: .92em; color: var(--room-tone); margin-top: auto; padding-top: .55em; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.display-day-track { height: clamp(6px, .42vw, 16px); min-height: 6px; margin-top: .7em; background: #2b3b50; border-radius: 2px; position: relative; overflow: hidden; }
.display-day-interval { position: absolute; height: 100%; background: var(--blue); opacity: .85; }
.display-now-marker { position: absolute; width: 2px; height: 100%; background: #fff; z-index: 1; }
.display-day-labels { display: flex; justify-content: space-between; margin-top: .35em; color: #8094ad; font-size: .55em; font-variant-numeric: tabular-nums; }
.track-unknown { background: repeating-linear-gradient(120deg, #344356 0 5px, #253247 5px 10px); }
.display-room-footer { display: flex; gap: 8px; align-items: center; justify-content: space-between; margin-top: 1em; font-size: .65em; color: #91a4ba; min-height: 24px; }
.display-pagination { display: flex; gap: 6px; }
.display-pagination button { border: 1px solid #34475f; border-radius: 4px; background: transparent; color: #8da2be; min-width: 30px; padding: .35em .6em; }
.display-pagination .active { color: var(--mint); background: #263f43; border-color: #507c72; }
.display-middle, .display-right { display: grid; grid-template-rows: minmax(0, 1.15fr) minmax(0, 1fr); min-height: 0; gap: clamp(12px, 1.05vw, 36px); }
.display-right { grid-template-rows: minmax(0, 1.25fr) minmax(0, 1fr); }
.equipment-display-body { display: flex; gap: 1.1em; align-items: center; flex: 1; min-height: 0; }
.display-donut { position: relative; width: 53%; max-height: 100%; aspect-ratio: 1; flex-shrink: 0; }
.display-donut > svg { display: block; width: 100%; height: 100%; transform: rotate(-90deg); fill: none; stroke-width: 9; }
.donut-track { stroke: #28374b; }
.stroke-mint { stroke: var(--mint); }.stroke-blue { stroke: var(--blue); }.stroke-amber { stroke: var(--amber); }.stroke-red { stroke: var(--red); }.stroke-muted { stroke: var(--muted); }
.display-donut > div { position: absolute; inset: 0; display: flex; justify-content: center; align-items: center; flex-direction: column; }
.display-donut strong { font-size: clamp(30px, 2.5vw, 90px); font-weight: 500; font-variant-numeric: tabular-nums; line-height: 1.2; }
.display-donut > div span { color: var(--wall-muted); font-size: .6em; margin-top: .4em; }
.display-equipment-legend { flex: 1; min-width: 0; display: flex; flex-direction: column; gap: .75em; font-size: .7em; }
.display-equipment-legend > div { display: flex; justify-content: space-between; align-items: center; gap: .4em; }
.display-equipment-legend b { font-size: 1.15em; font-weight: 500; font-variant-numeric: tabular-nums; }
.equipment-display-bottom { margin-top: 1em; padding-top: .8em; border-top: 1px solid var(--wall-line); display: flex; justify-content: space-between; align-items: center; font-size: .65em; color: var(--wall-muted); }
.equipment-display-bottom strong { color: var(--mint); font-size: 1.4em; margin-left: .25em; font-weight: 500; }
.workstation-headline { display: flex; gap: 1em; align-items: center; margin-block: auto; padding-block: .7em; }
.workstation-headline > strong { font-size: clamp(40px, 3.2vw, 120px); font-weight: 500; line-height: 1; color: var(--sky); font-variant-numeric: tabular-nums; }
.workstation-headline > div { font-size: .8em; }
.workstation-headline p { color: var(--wall-muted); font-size: .8em; margin-top: .5em; }
.workstation-headline > svg { margin-left: auto; width: 2.8em; height: 2.8em; color: #577080; opacity: .55; }
.workstation-track { display: flex; gap: 3px; background: #28374b; border-radius: 3px; overflow: hidden; height: clamp(9px, .65vw, 24px); margin-top: .7em; flex-shrink: 0; }
.workstation-track > span { height: 100%; min-width: 0; }
.workstation-legend { display: flex; flex-wrap: wrap; gap: .7em 1.2em; font-size: .65em; margin-top: 1em; color: var(--wall-muted); }
.workstation-legend b { color: #d7e2ee; font-weight: 500; }
.display-panel-note { margin-top: auto; padding-top: 1em; font-size: .62em; color: #8397ae; }
.attention-counter { color: var(--amber); font-size: .7em; border: 1px solid #665038; background: #40342955; padding: .3em .6em; border-radius: 4px; }
.display-alert-list { display: grid; grid-template-rows: repeat(4, minmax(0, 1fr)); gap: .5em; min-height: 0; flex: 1; }
.display-alert-item { --alert-tone: var(--amber); display: flex; gap: .65em; align-items: center; padding: .55em 0; min-width: 0; border-bottom: 1px solid #28364a; }
.display-alert-item:last-child { border-bottom: none; }.alert-red { --alert-tone: var(--red); }.alert-muted { --alert-tone: var(--muted); }
.alert-icon { display: grid; place-items: center; width: 2em; height: 2em; flex-shrink: 0; background: #263347; color: var(--alert-tone); border-radius: 5px; }
.alert-icon svg { width: 1.1em; height: 1.1em; }
.alert-copy { flex: 1; min-width: 0; }
.alert-copy h3 { font-size: .82em; font-weight: 500; white-space: nowrap; }
.alert-copy p { color: var(--wall-muted); font-size: .6em; margin-top: .35em; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.display-alert-item > strong { font-size: 1.65em; color: var(--alert-tone); font-weight: 500; font-variant-numeric: tabular-nums; white-space: nowrap; }
.display-alert-item > strong small { font-size: .38em; color: var(--wall-muted); margin-left: .3em; }
.display-attention-footer { display: flex; justify-content: space-between; color: #8fa2b8; font-size: .62em; margin-top: 1em; }
.display-quiet { flex: 1; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: .7em; min-height: 0; }
.display-quiet svg { color: var(--mint); width: 2.5em; height: 2.5em; }.display-quiet p { font-size: .85em; }.display-quiet span { color: var(--wall-muted); font-size: .65em; }
.display-notice .display-panel-heading > svg { color: var(--amber); width: 1.1em; }
.display-notice-date { display: flex; align-items: center; gap: .6em; font-size: .62em; color: var(--wall-muted); }
.display-notice-date b { color: var(--amber); font-weight: 500; background: #4d3d2b; padding: .25em .5em; border-radius: 3px; }
.display-notice > h3 { font-size: 1em; line-height: 1.6; margin-top: .6em; display: -webkit-box; -webkit-box-orient: vertical; -webkit-line-clamp: 2; overflow: hidden; font-weight: 550; }
.display-notice-content { color: #a9bbcf; font-size: .77em; line-height: 1.8; margin-top: .6em; white-space: pre-line; display: -webkit-box; -webkit-box-orient: vertical; -webkit-line-clamp: 4; overflow: hidden; overflow-wrap: anywhere; }
.display-notice-footer { display: flex; justify-content: space-between; gap: 8px; margin-top: auto; padding-top: .7em; font-size: .58em; color: #8297af; }
.display-empty { flex: 1; display: flex; align-items: center; justify-content: center; min-height: 60px; text-align: center; color: var(--wall-muted); font-size: .8em; }
.display-statusbar { display: flex; justify-content: space-between; align-items: center; gap: 1em; font-size: .67em; color: #91a5bc; min-height: 1.4em; }
.display-data-status { display: flex; align-items: center; gap: .6em; }.display-data-status > i { background: var(--mint); width: .5em; height: .5em; border-radius: 50%; flex-shrink: 0; }
.display-data-status.status-warning { color: var(--amber); }.status-warning > i { background: var(--amber); }
.display-update-info { display: flex; align-items: center; gap: 1em; white-space: nowrap; }.display-update-info > i { height: .7em; width: 1px; background: #42536a; }.fullscreen-error { color: var(--amber); }
.tone-mint { background: var(--mint); }.tone-blue { background: var(--blue); }.tone-amber { background: var(--amber); }.tone-red { background: var(--red); }.tone-muted { background: var(--muted); }
.display-compact .display-room-grid { grid-template-rows: repeat(2, minmax(0, 1fr)); }
.display-compact .metric-value { margin-block: .12em; }.display-compact .display-panel-heading { margin-bottom: .7em; }.display-compact .room-display-legend { padding-bottom: .7em; }.display-compact .display-notice-content { -webkit-line-clamp: 3; }
.refresh-spinning { animation: display-spin 1.2s linear infinite; }@keyframes display-spin { to { transform: rotate(360deg); } }
@media (min-width: 2400px) { .workshop-display { border-radius: 0; }.display-room-footer { min-height: 1.5em; } }
@media (max-width: 1199px) { .workshop-display { height: auto; min-height: 100dvh; overflow: visible; grid-template-rows: auto auto auto auto; }.display-header-right { gap: 16px; }.display-eyebrow { letter-spacing: .02em; }.display-layout { grid-template-columns: repeat(2, minmax(0, 1fr)); }.display-rooms { grid-column: 1 / -1; min-height: 540px; }.display-middle, .display-right { grid-template-rows: 280px 260px; }.display-room-grid { grid-template-rows: repeat(3, minmax(0, 1fr)); }.display-compact .display-room-grid { grid-template-rows: repeat(2, minmax(0, 1fr)); }.display-statusbar { flex-wrap: wrap; }.metric-value small { display: none; }.metric-detail > span:last-child { display: none; } }
@media (max-width: 699px) { .workshop-display { padding: 16px; gap: 16px; }.display-header { flex-wrap: wrap; gap: 16px; }.display-header-right { width: 100%; justify-content: space-between; }.display-clock { align-items: flex-start; }.display-eyebrow { font-size: 9px; }.display-brand h1 { font-size: 22px; }.brand-mark { width: 50px; height: 50px; font-size: 32px; flex-shrink: 0; }.display-brand { gap: 12px; }.display-metrics { grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 12px; }.metric-value strong { font-size: 38px; }.display-layout { grid-template-columns: minmax(0, 1fr); gap: 16px; }.display-panel { padding: 16px; }.display-rooms { min-height: 800px; }.display-room-grid, .display-compact .display-room-grid { grid-template-columns: minmax(0, 1fr); grid-template-rows: none; grid-auto-rows: minmax(150px, 1fr); }.display-panel-heading h2 { font-size: 16px; }.display-room-card h3 { font-size: 19px; }.display-room-top { font-size: 11px; }.display-room-meta { font-size: 11px; }.display-room-availability { font-size: 14px; }.display-day-labels { font-size: 9px; }.display-middle, .display-right { grid-template-rows: 300px 270px; }.display-update-info { flex-wrap: wrap; gap: .7em; font-size: 10px; }.display-statusbar { font-size: 11px; }.display-equipment-legend { font-size: 12px; }.workstation-legend { font-size: 11px; }.display-notice-content { font-size: 13px; }.display-notice-date, .display-notice-footer, .display-attention-footer { font-size: 10px; }.alert-copy h3 { font-size: 14px; }.alert-copy p { font-size: 11px; } }
@media (prefers-reduced-motion: reduce) { .refresh-spinning { animation: none; } }
</style>
