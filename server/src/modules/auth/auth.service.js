const bcrypt = require('bcryptjs');
const jwt = require('jsonwebtoken');
const { v4: uuidv4 } = require('uuid');
const db = require('../../database');
const config = require('../../config');
const { UnauthorizedError, ConflictError, NotFoundError } = require('../../utils/errors');
const { generateRefreshToken } = require('../../middleware/auth');

class AuthService {
  async login(username, password) {
    const user = db.prepare('SELECT * FROM users WHERE username = ?').get(username);
    if (!user) throw new UnauthorizedError('用户名或密码错误');
    if (user.status !== 'active') throw new UnauthorizedError('账户已被禁用，请联系管理员');

    const valid = await bcrypt.compare(password, user.password);
    if (!valid) throw new UnauthorizedError('用户名或密码错误');

    const accessToken = jwt.sign(
      { userId: user.id, role: user.role },
      config.jwt.secret,
      { expiresIn: config.jwt.expiresIn }
    );

    const refreshToken = generateRefreshToken();
    const expiresAt = new Date(Date.now() + 7 * 24 * 60 * 60 * 1000).toISOString();
    db.prepare('INSERT INTO refresh_tokens (id, user_id, token, expires_at) VALUES (?, ?, ?, ?)')
      .run(uuidv4(), user.id, refreshToken, expiresAt);

    db.prepare('UPDATE users SET last_login_at = ? WHERE id = ?')
      .run(new Date().toISOString(), user.id);

    const { password: _, ...userWithoutPassword } = user;
    return { user: userWithoutPassword, accessToken, refreshToken };
  }

  async register(data) {
    const existing = db.prepare('SELECT id FROM users WHERE username = ?').get(data.username);
    if (existing) throw new ConflictError('用户名已存在');

    const hashedPassword = await bcrypt.hash(data.password, 12);
    const id = uuidv4();
    const now = new Date().toISOString();

    db.prepare(
      'INSERT INTO users (id, username, password, display_name, email, phone, department, role, status, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)'
    ).run(id, data.username, hashedPassword, data.display_name, data.email, data.phone, data.department, 'engineer', 'active', now, now);

    const user = db.prepare('SELECT id, username, display_name, email, phone, department, role, status, created_at FROM users WHERE id = ?').get(id);

    const accessToken = jwt.sign({ userId: user.id, role: user.role }, config.jwt.secret, { expiresIn: config.jwt.expiresIn });
    const refreshToken = generateRefreshToken();
    const expiresAt = new Date(Date.now() + 7 * 24 * 60 * 60 * 1000).toISOString();
    db.prepare('INSERT INTO refresh_tokens (id, user_id, token, expires_at) VALUES (?, ?, ?, ?)').run(uuidv4(), user.id, refreshToken, expiresAt);

    return { user, accessToken, refreshToken };
  }

  async refreshAccessToken(token) {
    const stored = db.prepare('SELECT * FROM refresh_tokens WHERE token = ?').get(token);
    if (!stored) throw new UnauthorizedError('无效的刷新令牌');
    if (new Date(stored.expires_at) < new Date()) {
      db.prepare('DELETE FROM refresh_tokens WHERE id = ?').run(stored.id);
      throw new UnauthorizedError('刷新令牌已过期');
    }

    const user = db.prepare('SELECT * FROM users WHERE id = ?').get(stored.user_id);
    if (!user || user.status !== 'active') throw new UnauthorizedError('用户不可用');

    db.prepare('DELETE FROM refresh_tokens WHERE id = ?').run(stored.id);

    const accessToken = jwt.sign({ userId: user.id, role: user.role }, config.jwt.secret, { expiresIn: config.jwt.expiresIn });
    const newRefreshToken = generateRefreshToken();
    const expiresAt = new Date(Date.now() + 7 * 24 * 60 * 60 * 1000).toISOString();
    db.prepare('INSERT INTO refresh_tokens (id, user_id, token, expires_at) VALUES (?, ?, ?, ?)').run(uuidv4(), user.id, newRefreshToken, expiresAt);

    return { accessToken, refreshToken: newRefreshToken };
  }

  async changePassword(userId, oldPassword, newPassword) {
    const user = db.prepare('SELECT * FROM users WHERE id = ?').get(userId);
    if (!user) throw new NotFoundError('用户不存在');
    const valid = await bcrypt.compare(oldPassword, user.password);
    if (!valid) throw new UnauthorizedError('原密码错误');
    const hashed = await bcrypt.hash(newPassword, 12);
    db.prepare('UPDATE users SET password = ?, updated_at = ? WHERE id = ?').run(hashed, new Date().toISOString(), userId);
    db.prepare('DELETE FROM refresh_tokens WHERE user_id = ?').run(userId);
  }

  async logout(userId, refreshToken) {
    if (refreshToken) {
      db.prepare('DELETE FROM refresh_tokens WHERE token = ? AND user_id = ?').run(refreshToken, userId);
    } else {
      db.prepare('DELETE FROM refresh_tokens WHERE user_id = ?').run(userId);
    }
  }

  async getProfile(userId) {
    const user = db.prepare('SELECT id, username, display_name, email, phone, department, role, status, last_login_at, created_at FROM users WHERE id = ?').get(userId);
    if (!user) throw new NotFoundError('用户不存在');
    return user;
  }
}

module.exports = new AuthService();