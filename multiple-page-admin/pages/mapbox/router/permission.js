import router from './index'
import { createSSOGuard } from '@/utils/sso'

const ssoGuard = createSSOGuard({
  ssoLoginUrl: import.meta.env.VITE_SSO_LOGIN_URL,
  appLoginUrl: '/sso/auth/verifyTicket'
})

router.beforeEach(ssoGuard)
