Page({
  data: {
    account: '',
    password: '',
    showPassword: false,
    loading: false,
  },

  onAccountInput(e) {
    this.setData({ account: (e?.detail?.value || '').trim() })
  },

  onPasswordInput(e) {
    this.setData({ password: e?.detail?.value || '' })
  },

  toggleShowPassword() {
    this.setData({ showPassword: !this.data.showPassword })
  },

  onForgotPassword() {
    wx.showModal({
      title: '提示',
      content: '请联系辅导员重置密码',
      showCancel: false,
      confirmText: '我知道了',
    })
  },

  onSubmit() {
    if (this.data.loading) return

    const username = (this.data.account || '').trim()
    const password = this.data.password || ''

    if (!username) {
      wx.showToast({ title: '请输入账号', icon: 'none' })
      return
    }
    if (!password) {
      wx.showToast({ title: '请输入密码', icon: 'none' })
      return
    }

    this.setData({ loading: true })

    wx.request({
      url: 'http://localhost:8080/user/login',
      method: 'GET',
      data: { username, password },
      success: (res) => {
        const { code, msg } = res.data || {}

        if (res.statusCode === 200 && code === 1) {
          const headers = res.header || {}
          const token =
            headers.Authentication ||
            headers.authentication ||
            headers.AUTHENTICATION ||
            null

          if (token) {
            wx.setStorageSync('token', String(token))
          } else {
            wx.showToast({
              title: '登录成功，但未返回 Authentication',
              icon: 'none',
            })
          }

          wx.setStorageSync('username', username)

          wx.showToast({ title: '登录成功', icon: 'success' })
          setTimeout(() => {
            wx.reLaunch({ url: '/pages/timetable/timetable' })
          }, 300)
        } else if (code === 0) {
          wx.showToast({ title: msg || '用户名或密码错误', icon: 'none' })
        } else {
          wx.showToast({ title: '登录失败，请稍后重试', icon: 'none' })
        }
      },
      fail: () => {
        wx.showToast({ title: '无法连接服务器', icon: 'none' })
      },
      complete: () => {
        this.setData({ loading: false })
      },
    })
  },
})

