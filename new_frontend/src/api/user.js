import request from '@/utils/request'
// 登录
export function userLogin(account, password) {
    return request({
        url: '/user/login',
        method: 'post',
        headers: {
            'Content-Type': 'application/json',
            isToken: false
          },
        data: { account, password }
    })
}

export function userRegister(username, account, password) {
    return request({
        url: '/user/register',
        method: 'post',
        headers: {
            'Content-Type': 'application/json'
        },
        data: { // 这里应该是 `data` 而不是 `params`
            username,
            account,
            password
        }
    })
}

// 获取用户信息
export function getUserInfo() {
    return request({
        url: '/user/info',
        method: 'get',
        headers: {
            'Content-Type': 'application/json',
            isToken: true
        }
    })
}

// 更新用户信息
export function updateUserInfo(data) {
    return request({
        url: '/user/updateInfo',
        method: 'post',
        headers: {
            'Content-Type': 'application/json',
            isToken: true
        },
        data
    })
}

// 修改密码
export function changePassword(data) {
    return request({
        url: '/user/changePassword',
        method: 'post',
        headers: {
            'Content-Type': 'application/json',
            isToken: true
        },
        data
    })
}

