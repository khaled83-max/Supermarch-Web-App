import sys

new_html = """<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>SuperMarché — Connexion</title>
  <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800&family=Outfit:wght@400;500;600;700;800&display=swap" rel="stylesheet">
  <link rel="stylesheet" href="css/variables.css">
  <link rel="stylesheet" href="css/login.css">
</head>
<body>

<div class="login-page" id="loginPage">
  <!-- Background Particles -->
  <div class="bg-particles"></div>

  <!-- Theme Switch -->
  <button class="login-theme-switch" id="themeSwitchBtn" onclick="toggleTheme()" title="Changer le thème">☀️</button>

  <div class="login-container">
    <div class="login-card">
      <div class="brand">
        <div class="brand-icon-wrapper">🛍️</div>
        <h1>SuperMarché</h1>
        <p>Retail Management System</p>
      </div>

      <div class="role-toggle">
        <button class="role-btn active" data-role="admin" onclick="setRole('admin')">👔 Admin</button>
        <button class="role-btn" data-role="client" onclick="setRole('client')">🛒 Client</button>
      </div>

      <!-- ======= LOGIN FORM ======= -->
      <div class="form-view active" id="view-login">
        <div class="form-error" id="errorMsg">
          <span>⚠️</span><span id="errorText">Identifiants incorrects.</span>
        </div>

        <div class="form-group" id="adminNameGroup">
          <label for="loginNom">Nom d'utilisateur</label>
          <div class="input-wrapper">
            <input type="text" id="loginNom" placeholder="Admin" value="Admin" autocomplete="username" autofocus>
            <span class="input-icon" id="iconUser"></span>
          </div>
          <div class="field-hint" id="hintUser"></div>
        </div>

        <div class="form-group" id="clientSelectGroup" style="display:none">
          <label for="clientSelect">Choisir le compte client</label>
          <div class="input-wrapper">
            <select id="clientSelect">
              <option value="Ali">Ali</option>
              <option value="Sonia">Sonia</option>
              <option value="Mehdi">Mehdi</option>
            </select>
          </div>
        </div>

        <div class="form-group">
          <label for="loginMdp">Mot de passe</label>
          <div class="input-wrapper">
            <input type="password" id="loginMdp" placeholder="••••••••" value="admin123" autocomplete="current-password">
            <span class="input-icon" id="iconPass"></span>
            <button class="password-toggle" id="passToggle" onclick="togglePassword()" type="button" title="Afficher/masquer">👁</button>
          </div>
          <div class="field-hint" id="hintPass"></div>
        </div>

        <div class="options-row">
          <label class="remember-me">
            <input type="checkbox" id="rememberMe"> Se souvenir de moi
          </label>
          <a class="forgot-link" onclick="openForgotModal()" style="cursor:pointer">Mot de passe oublié ?</a>
        </div>

        <button class="btn-submit" id="loginBtn" onclick="seConnecter()">
          <span class="spinner"></span>
          <span class="btn-text">Se connecter</span>
        </button>

        <div class="form-footer">
          Nouveau ? <a onclick="showView('register')" style="cursor:pointer">Créer un compte</a>
        </div>

        <div class="credentials-hint" id="credHint">
          <strong>🔑 Accès Test</strong>
          <div class="hint-row">
            <span>Admin: <strong>Admin / admin123</strong></span>
            <span>Client: <strong>Ali / ali123</strong></span>
          </div>
        </div>
      </div>

      <!-- ======= REGISTER FORM ======= -->
      <div class="form-view" id="view-register">
        <div class="form-error" id="regError">
          <span>⚠️</span><span id="regErrorText"></span>
        </div>

        <div class="form-group">
          <label for="regNom">Nom d'utilisateur</label>
          <div class="input-wrapper">
            <input type="text" id="regNom" placeholder="Nouveau compte" autocomplete="off">
            <span class="input-icon" id="iconRegUser"></span>
          </div>
          <div class="field-hint" id="hintRegUser"></div>
        </div>

        <div class="form-group">
          <label for="regMdp">Mot de passe</label>
          <div class="input-wrapper">
            <input type="password" id="regMdp" placeholder="••••••••" autocomplete="new-password">
            <span class="input-icon" id="iconRegPass"></span>
            <button class="password-toggle" onclick="toggleRegPassword()" type="button" title="Afficher/masquer">👁</button>
          </div>
          <div class="strength-bar" id="strengthBar">
            <div class="bar-segment" id="seg1"></div>
            <div class="bar-segment" id="seg2"></div>
            <div class="bar-segment" id="seg3"></div>
            <div class="bar-segment" id="seg4"></div>
          </div>
          <div class="strength-label" id="strengthLabel"></div>
        </div>

        <div class="form-group">
          <label for="regMdpConfirm">Confirmer</label>
          <div class="input-wrapper">
            <input type="password" id="regMdpConfirm" placeholder="••••••••" autocomplete="new-password">
            <span class="input-icon" id="iconRegConfirm"></span>
          </div>
          <div class="field-hint" id="hintRegConfirm"></div>
        </div>

        <button class="btn-submit" id="regBtn" onclick="registerUser()">
          <span class="spinner"></span>
          <span class="btn-text">S'inscrire</span>
        </button>

        <div class="form-footer">
          Déjà inscrit ? <a onclick="showView('login')" style="cursor:pointer">Se connecter</a>
        </div>
      </div>

    </div>
  </div>
</div>

<!-- Forgot Modal -->
<div class="modal-overlay" id="forgotModal">
  <div class="modal">
    <h3>Mot de passe oublié</h3>
    <p>Entrez votre identifiant pour récupérer votre mot de passe.</p>
    <div class="form-group">
      <label for="forgotUser">Nom d'utilisateur</label>
      <div class="input-wrapper">
        <input type="text" id="forgotUser" placeholder="Admin">
      </div>
    </div>
    <div class="form-error" id="forgotError">
      <span>⚠️</span><span id="forgotErrorText"></span>
    </div>
    <button class="btn-submit" id="forgotBtn" onclick="handleForgotPassword()">
      <span class="spinner"></span>
      <span class="btn-text">Réinitialiser</span>
    </button>
    <div class="modal-actions">
      <button class="btn btn-primary" onclick="closeForgotModal()" style="width:100%">Fermer</button>
    </div>
  </div>
</div>

<div class="toast-container" id="toastContainer"></div>

"""

with open('login.html', 'r', encoding='utf-8') as f:
    content = f.read()

script_start = content.find('<script>')
if script_start == -1:
    print('No <script> tag found')
    sys.exit(1)

js_content = content[script_start:]

with open('login.html', 'w', encoding='utf-8') as f:
    f.write(new_html + js_content)
print('Rewrote login.html')
