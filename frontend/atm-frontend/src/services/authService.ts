// 登录状态管理服务
class AuthService {
  private currentUser: { username: string; role: string } | null = null;

  // 登录 (已废弃，使用后端API进行登录验证)
  // login(username: string, password: string): boolean {
  //   // 此方法已废弃，登录验证已移至LoginView.vue组件中通过API调用完成
  //   console.warn('此方法已废弃，请使用后端API进行登录验证');
  //   return false;
  // }
  
  // 设置当前用户
  setCurrentUser(user: { id?: number; username: string; role: string }): void {
    this.currentUser = { username: user.username, role: user.role };
    localStorage.setItem('currentUser', JSON.stringify({ ...user }));
  }

  // 登出
  logout(): void {
    this.currentUser = null;
    localStorage.removeItem('currentUser');
  }

  // 获取当前用户
  getCurrentUser(): { id?: number; username: string; role: string } | null {
    if (!this.currentUser) {
      const storedUser = localStorage.getItem('currentUser');
      if (storedUser) {
        this.currentUser = JSON.parse(storedUser);
      }
    }
    return this.currentUser;
  }

  // 检查是否已登录
  isLoggedIn(): boolean {
    return !!this.getCurrentUser();
  }

  // 检查是否为管理员
  isAdmin(): boolean {
    const user = this.getCurrentUser();
    return user ? user.role === 'ADMIN' : false;
  }
}

export default new AuthService();