import JSEncrypt from 'jsencrypt'
import request from '@/utils/request'

export async function encryptPassword(password: string) {
  const keyRes = await request.get('/common/auth/public-key') as any
  const encryptor = new JSEncrypt()
  encryptor.setPublicKey(keyRes.data)
  const encrypted = encryptor.encrypt(password)
  if (!encrypted) throw new Error('密码加密失败')
  return encrypted
}

export const authApi = {
  getCaptcha: () => request.get('/common/auth/captcha'),
  getUserInfo: () => request.get('/common/auth/user-info'),
  changePassword: (data: { oldPassword: string; newPassword: string }) => request.post('/common/auth/change-password', data),
  updateProfile: (data: { realName?: string; email?: string; avatar?: string }) => request.post('/common/auth/update-profile', data),
  authorize: (params: { clientId: string; redirectUri: string; state?: string; targetApp?: string }) =>
    request.get('/common/auth/authorize', { params }),
  approveAuthorize: (data: { clientId: string; redirectUri: string; state?: string; targetApp?: string }) =>
    request.post('/common/auth/authorize', data),
  exchangeCode: (data: { clientId: string; clientSecret: string; code: string; redirectUri: string }) =>
    request.post('/common/auth/exchange-code', data),
  login: (data: { username: string; password: string; captchaCode: string; captchaKey: string }) =>
    request.post('/common/auth/token', data),
  myApps: () => request.get('/common/auth/my-apps'),
}
