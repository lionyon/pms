const authService = require('./auth.service');

class AuthController {
  async login(req, res, next) {
    try {
      const result = await authService.login(req.body.username, req.body.password);
      res.json({ success: true, code: 200, message: '登录成功', data: result });
    } catch (err) { next(err); }
  }

  async register(req, res, next) {
    try {
      const result = await authService.register(req.body);
      res.status(201).json({ success: true, code: 201, message: '注册成功', data: result });
    } catch (err) { next(err); }
  }

  async refreshToken(req, res, next) {
    try {
      const result = await authService.refreshAccessToken(req.body.refreshToken);
      res.json({ success: true, code: 200, data: result });
    } catch (err) { next(err); }
  }

  async logout(req, res, next) {
    try {
      await authService.logout(req.user.id, req.body.refreshToken);
      res.json({ success: true, code: 200, message: '已退出登录' });
    } catch (err) { next(err); }
  }

  async changePassword(req, res, next) {
    try {
      await authService.changePassword(req.user.id, req.body.old_password, req.body.new_password);
      res.json({ success: true, code: 200, message: '密码修改成功，请重新登录' });
    } catch (err) { next(err); }
  }

  async profile(req, res, next) {
    try {
      const user = await authService.getProfile(req.user.id);
      res.json({ success: true, code: 200, data: user });
    } catch (err) { next(err); }
  }
}

module.exports = new AuthController();