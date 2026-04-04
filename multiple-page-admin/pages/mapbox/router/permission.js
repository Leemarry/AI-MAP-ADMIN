import router from './index'
import { createSSOGuard } from '@/utils/sso'

const ssoGuard = createSSOGuard({
  ssoLoginUrl: 'http://localhost:8025/#/login',
  appLoginUrl: '/sso/auth/verifyTicket'
})

router.beforeEach(ssoGuard)
