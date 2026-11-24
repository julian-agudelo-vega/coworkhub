/* Cliente de la API REST de CoWorkHub. Guarda el token en sessionStorage. */
const Api = (() => {
  const KEY = 'coworkhub.session';

  function readSession() {
    try { return JSON.parse(sessionStorage.getItem(KEY)); } catch { return null; }
  }

  function saveSession(data) {
    try { sessionStorage.setItem(KEY, JSON.stringify(data)); } catch { /* sin almacenamiento */ }
  }

  function clearSession() {
    try { sessionStorage.removeItem(KEY); } catch { /* sin almacenamiento */ }
  }

  async function request(method, path, body) {
    const session = readSession();
    const headers = {};
    if (body !== undefined) headers['Content-Type'] = 'application/json';
    if (session && session.token) headers['Authorization'] = 'Bearer ' + session.token;
    const response = await fetch(path, {
      method,
      headers,
      body: body !== undefined ? JSON.stringify(body) : undefined
    });
    const text = await response.text();
    const data = text ? JSON.parse(text) : null;
    if (response.status === 401 && path !== '/auth/login') {
      clearSession();
      window.location.href = 'index.html';
    }
    if (!response.ok) {
      const message = data && data.error ? `${data.error} (${data.codigo})` : `Error ${response.status}`;
      throw new Error(message);
    }
    return data;
  }

  return {
    session: readSession,
    saveSession,
    clearSession,
    login: (usuario, contrasena) => request('POST', '/auth/login', { usuario, contrasena }),
    get: (path) => request('GET', path),
    post: (path, body) => request('POST', path, body),
    put: (path, body) => request('PUT', path, body),
    patch: (path) => request('PATCH', path),
    del: (path) => request('DELETE', path)
  };
})();
