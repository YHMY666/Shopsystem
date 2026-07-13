// 邮箱验证
export const validateEmail = (email) => {
    const re = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
    return re.test(email)
}

// 手机号验证
export const validatePhone = (phone) => {
    const re = /^1[3-9]\d{9}$/
    return re.test(phone)
}

// 密码强度验证
export const validatePassword = (password) => {
    // 至少8位，包含字母和数字
    const re = /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d@$!%*#?&]{6,}$/
    return re.test(password)
}

// 用户名验证
export const validateUsername = (username) => {
    // 4-20位，字母数字下划线
    const re = /^[a-zA-Z0-9_]{4,20}$/
    return re.test(username)
}

// 表单验证规则
export const formRules = {
    required: (message = '此项为必填项') => ({
        required: true,
        message,
        trigger: 'blur'
    }),

    email: () => ({
        validator: (rule, value, callback) => {
            if (!value) {
                callback()
            } else if (!validateEmail(value)) {
                callback(new Error('请输入有效的邮箱地址'))
            } else {
                callback()
            }
        },
        trigger: 'blur'
    }),

    phone: () => ({
        validator: (rule, value, callback) => {
            if (!value) {
                callback()
            } else if (!validatePhone(value)) {
                callback(new Error('请输入有效的手机号码'))
            } else {
                callback()
            }
        },
        trigger: 'blur'
    }),

    password: () => ({
        validator: (rule, value, callback) => {
            if (!value) {
                callback()
            } else if (value.length < 6) {
                callback(new Error('密码长度不能小于6位'))
            } else if (!validatePassword(value)) {
                callback(new Error('密码必须包含字母和数字'))
            } else {
                callback()
            }
        },
        trigger: 'blur'
    }),

    username: () => ({
        validator: (rule, value, callback) => {
            if (!value) {
                callback()
            } else if (value.length < 4 || value.length > 20) {
                callback(new Error('用户名长度必须在4-20位之间'))
            } else if (!validateUsername(value)) {
                callback(new Error('用户名只能包含字母、数字和下划线'))
            } else {
                callback()
            }
        },
        trigger: 'blur'
    })
}