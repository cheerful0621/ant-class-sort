function normalizeCourse(c) {
  const o = c || {}
  // 后端字段可能是驼峰，也可能是下划线（如 week_day/time_slot/course_name）
  const weekDay = Number(o.weekDay ?? o.week_day)
  const timeSlot = Number(o.timeSlot ?? o.time_slot)

  return {
    ...o,
    weekDay,
    timeSlot,
    courseName: o.courseName ?? o.course_name ?? '',
    roomName: o.roomName ?? o.room_name ?? '',
    teacherName: o.teacherName ?? o.teacher_name ?? '',
    startWeek: o.startWeek ?? o.start_week,
    endWeek: o.endWeek ?? o.end_week,
    weeksType: o.weeksType ?? o.weeks_type,
    assessmentType: o.assessmentType ?? o.assessment_type,
  }
}

function buildGrid(courses) {
  const map = new Map()

  ;(courses || []).forEach((c) => {
    const nc = normalizeCourse(c)
    const day = Number(nc.weekDay)
    const slot = Number(nc.timeSlot)
    if (!Number.isFinite(day) || !Number.isFinite(slot)) return
    if (day < 1 || day > 7) return
    if (slot < 1 || slot > 5) return

    const key = `${slot}-${day}`
    const prev = map.get(key) || []
    prev.push(nc)
    map.set(key, prev)
  })

  const cells = []
  for (let slot = 1; slot <= 5; slot += 1) {
    for (let day = 1; day <= 7; day += 1) {
      const key = `${slot}-${day}`
      const list = map.get(key) || []

      if (list.length === 0) {
        cells.push({ key, slot, day, title: '', sub: '' })
        continue
      }

      const first = list[0] || {}
      const title =
        list.length === 1
          ? `${first.courseName || ''}`
          : `${first.courseName || ''} 等${list.length}门`
      const sub = `${first.roomName || ''}`.trim()

      cells.push({ key, slot, day, title, sub })
    }
  }

  return { cells, map }
}

function getWeekDayLabel(day) {
  const labels = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
  return labels[day - 1] || `周${day}`
}

function getTimeSlotLabel(slot) {
  const labels = ['1-2节', '3-4节', '5-6节', '7-8节', '9-10节']
  return labels[slot - 1] || `第${slot}段`
}

function getAssessmentTypeLabel(v) {
  const s = String(v ?? '')
  if (s === '1') return '考试'
  if (s === '2') return '考察'
  return ''
}

function getWeeksTypeLabel(v) {
  const n = Number(v)
  if (n === 0) return '每周'
  if (n === 1) return '单周'
  if (n === 2) return '双周'
  return ''
}

Page({
  data: {
    username: '',
    loading: false,
    dayLabels: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
    cells: [],
  },

  onShow() {
    const username = wx.getStorageSync('username')
    this.setData({ username: username ? String(username) : '' })
  },

  onLoad() {
    this.fetchTimetable()
  },

  fetchTimetable() {
    const token = wx.getStorageSync('token')
    if (!token) {
      wx.showToast({ title: '未登录或缺少token', icon: 'none' })
      this.setData({ cells: buildGrid([]).cells })
      return
    }

    this.setData({ loading: true })

    wx.request({
      url: 'http://localhost:8080/user/course/timetable',
      method: 'GET',
      header: {
        Authentication: String(token),
      },
      success: (res) => {
        const { code, msg, data } = res.data || {}
        if (res.statusCode === 200 && code === 1 && Array.isArray(data)) {
          const { cells, map } = buildGrid(data)
          this._cellMap = map
          this.setData({ cells })
        } else {
          wx.showToast({ title: msg || '课表获取失败', icon: 'none' })
          this.setData({ cells: buildGrid([]).cells })
        }
      },
      fail: () => {
        wx.showToast({ title: '无法连接服务器', icon: 'none' })
        this.setData({ cells: buildGrid([]).cells })
      },
      complete: () => {
        this.setData({ loading: false })
      },
    })
  },

  onCellTap(e) {
    const slot = Number(e?.currentTarget?.dataset?.slot)
    const day = Number(e?.currentTarget?.dataset?.day)
    if (!Number.isFinite(slot) || !Number.isFinite(day)) return

    const key = `${slot}-${day}`
    const list = (this._cellMap && this._cellMap.get(key)) || []
    if (!list.length) return

    const lines = list.map((c) => {
      const weeks =
        c.startWeek && c.endWeek ? `${c.startWeek}-${c.endWeek}周` : ''
      const weeksType = getWeeksTypeLabel(c.weeksType)
      const weeksText = [weeks, weeksType].filter(Boolean).join(' ')
      const room = c.roomName ? `@${c.roomName}` : ''
      const teacher = c.teacherName ? ` ${c.teacherName}` : ''
      const assessment = getAssessmentTypeLabel(c.assessmentType)
      const extra = [assessment, weeksText].filter(Boolean).join('｜')
      return `${c.courseName || ''}${teacher}${room}${extra ? `\n${extra}` : ''}`.trim()
    })

    wx.showModal({
      title: `${getWeekDayLabel(day)} ${getTimeSlotLabel(slot)}`,
      content: lines.join('\n\n'),
      showCancel: false,
      confirmText: '知道了',
    })
  },
})

