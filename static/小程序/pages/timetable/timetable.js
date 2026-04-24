Page({
  data: {
    username: '',
  },

  onShow() {
    const username = wx.getStorageSync('username')
    this.setData({ username: username ? String(username) : '' })
  },

  onQueryTimetable() {
    wx.navigateTo({ url: '/pages/timetableGrid/timetableGrid' })
  },
})

