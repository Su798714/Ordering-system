const config = require('./config.js')
const decodeCookie = require('./decodeCookie.js')
var sess = wx.getStorageSync('JSESSIONID')

module.exports = function (path, data, method) {
  return new Promise((resolve, reject) => {
    const header = {}
    if (sess) {
      header['Cookie'] = 'JSESSIONID=' + sess
    }
    wx.request({
      url: config.baseUrl + path,
      method: method || 'GET',
      data: data,
      header: header,
      success: res => {
        const rawCookie = res.header && (res.header['Set-Cookie'] || res.header['set-cookie'])
        if (rawCookie) {
          const cookie = Array.isArray(rawCookie) ? rawCookie.join(',') : rawCookie
          const cookies = decodeCookie(cookie)
          if (cookies['JSESSIONID']) {
            sess = cookies['JSESSIONID']
            wx.setStorageSync('JSESSIONID', sess)
          }
        }

        // 请求成功
        if (res.statusCode !== 200) {
          fail('服务器异常', reject)
          return
        }

        if (res.data && res.data.code === 0) {
          fail(res.data.msg || '操作失败', reject)
          return
        }

        resolve(res.data)
      },
      fail: function () {
        // 请求失败
        fail('加载数据失败', reject)
      }
    })
  })
}

function fail(title, callback) {
  wx.hideLoading()
  wx.showModal({
    title: title,
    confirmText: '重试',
    success: res => {
      if (res.confirm) {
        callback()
      }
    }
  })
}
