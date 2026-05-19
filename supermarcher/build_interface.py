import sys

new_html = """<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>SuperMarché — Interface</title>
  <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800&family=Outfit:wght@400;500;600;700;800&display=swap" rel="stylesheet">
  <link rel="stylesheet" href="css/variables.css">
  <link rel="stylesheet" href="css/interface.css">
</head>
<body class="dark-theme">

<div class="app" id="app" style="display: flex;">

  <!-- Sidebar -->
  <aside class="sidebar" id="sidebar">
    <div class="sidebar-logo">
      <div class="logo-icon">🛒</div>
      <h2 style="display:none">SuperMarché</h2>
      <span id="roleLabel" style="display:none"></span>
    </div>

    <div id="navAdmin">
      <button class="nav-item active" onclick="showPage('dashboard')" data-tooltip="Tableau de bord">
        <span class="icon">📊</span>
      </button>
      <button class="nav-item" onclick="showPage('produits')" data-tooltip="Produits">
        <span class="icon">📦</span>
      </button>
      <button class="nav-item" onclick="showPage('commandes')" data-tooltip="Commandes">
        <span class="icon">📋</span>
        <span class="badge-count" id="nbCommandes">0</span>
      </button>
      <button class="nav-item" onclick="showPage('stock')" data-tooltip="Alertes Stock">
        <span class="icon">⚠️</span>
      </button>
    </div>

    <div id="navClient" style="display:none">
      <button class="nav-item active" onclick="showPage('catalogue')" data-tooltip="Catalogue">
        <span class="icon">🏪</span>
      </button>
      <button class="nav-item" onclick="showPage('panier')" data-tooltip="Mon Panier">
        <span class="icon">🛒</span>
        <span class="badge-count" id="nbPanier">0</span>
      </button>
      <button class="nav-item" onclick="showPage('mescommandes')" data-tooltip="Mes Commandes">
        <span class="icon">📦</span>
      </button>
    </div>

    <div class="sidebar-footer">
      <button class="theme-switch-btn" id="themeSwitchBtn" onclick="toggleTheme()" title="Thème">☀️</button>
      
      <div class="user-info">
        <div class="avatar admin" id="sidebarAvatar">A</div>
        <div class="user-info-text">
          <div class="name" id="sidebarNom">Admin</div>
          <div class="role" id="sidebarRole">Administrateur</div>
        </div>
      </div>
      
      <button class="nav-item" onclick="seDeconnecter()" data-tooltip="Se déconnecter">
        <span class="icon">🚪</span>
      </button>
    </div>
  </aside>

  <!-- Main Wrapper -->
  <div class="main-wrapper" style="flex:1;">
    
    <!-- Top Header Bar -->
    <header class="top-header">
      <div class="page-title">
        <span class="icon">✨</span>
        <span id="headerPageTitle">SuperMarché OS</span>
      </div>
      <div class="search-bar">
        <input type="text" placeholder="Rechercher (Simulé)...">
      </div>
      <div class="header-actions">
        <span class="bell-icon">🔔<span class="bell-badge"></span></span>
      </div>
    </header>

    <main class="main-content">
      
      <!-- Dashboard (admin) -->
      <div class="page active" id="page-dashboard">
        <div class="stats-grid">
          <div class="stat-card">
            <div class="stat-label">Produits</div>
            <div class="stat-value" id="stat-produits">0</div>
            <div class="stat-sub">en catalogue</div>
            <div class="stat-icon-chip">📦</div>
          </div>
          <div class="stat-card">
            <div class="stat-label">Commandes</div>
            <div class="stat-value" id="stat-commandes">0</div>
            <div class="stat-sub">passées aujourd'hui</div>
            <div class="stat-icon-chip">📋</div>
          </div>
          <div class="stat-card">
            <div class="stat-label">Stock bas</div>
            <div class="stat-value" id="stat-alertes">0</div>
            <div class="stat-sub">alertes actives</div>
            <div class="stat-icon-chip">⚠️</div>
          </div>
          <div class="stat-card">
            <div class="stat-label">Revenus</div>
            <div class="stat-value" id="stat-revenus">0</div>
            <div class="stat-sub">DT total</div>
            <div class="stat-icon-chip">💰</div>
          </div>
        </div>

        <div class="dashboard-panels">
          <div class="panel" style="grid-column: span 2;">
            <h2>Aperçu des produits</h2>
            <div style="overflow-x:auto;">
              <table id="dashTable">
                <thead><tr><th>Produit</th><th>Prix</th><th>Stock</th><th>Statut</th></tr></thead>
                <tbody id="dashTableBody"></tbody>
              </table>
            </div>
          </div>
        </div>
      </div>

      <!-- Produits (admin) -->
      <div class="page" id="page-produits">
        <div class="form-inline-bar">
          <span style="font-size:18px; font-weight:800; margin-right:12px;">+</span>
          <input type="text" id="pNom" placeholder="Nom du produit">
          <input type="number" id="pPrix" placeholder="Prix (DT)" step="0.01">
          <input type="number" id="pQte" placeholder="Quantité">
          <button class="btn btn-primary" onclick="ajouterProduit()">Ajouter</button>
        </div>
        
        <div class="panel">
          <table>
            <thead><tr><th>Produit</th><th>Prix (DT)</th><th>Stock</th><th>Statut</th><th>Actions</th></tr></thead>
            <tbody id="produitsTableBody"></tbody>
          </table>
        </div>
      </div>

      <!-- Commandes (admin) -->
      <div class="page" id="page-commandes">
        <div class="panel">
          <table>
            <thead><tr><th>#</th><th>Client</th><th>Produits</th><th>Total (DT)</th><th>Date</th></tr></thead>
            <tbody id="commandesTableBody"></tbody>
          </table>
          <p id="noCommandes" style="text-align:center; padding:24px;">Aucune commande pour le moment.</p>
        </div>
      </div>

      <!-- Alertes Stock (admin) -->
      <div class="page" id="page-stock">
        <div class="panel">
          <div id="alertesSection"></div>
        </div>
      </div>

      <!-- Catalogue (client) -->
      <div class="page" id="page-catalogue">
        <div class="product-grid" id="productGrid"></div>
      </div>

      <!-- Panier (client) -->
      <div class="page" id="page-panier">
        <div class="panel" style="max-width: 600px; margin: 0 auto;">
          <h2 style="border-bottom:1px solid var(--surface-border); padding-bottom:16px; margin-bottom:16px;">Mon Panier</h2>
          <div class="panier-items" id="panierItems"></div>
          
          <div class="panier-total" id="panierTotal" style="display:none; margin-top:24px; padding-top:16px; border-top:1px solid var(--surface-border);">
            <span class="t-label" style="font-size:14px; color:var(--text-muted); font-weight:600;">Total à payer</span>
            <span class="t-value" id="panierTotalVal" style="font-size:24px; font-weight:800;">0 DT</span>
          </div>
          
          <p id="panierVide" style="text-align:center; padding:40px 0;">Votre panier est vide.</p>
          
          <div id="panierBtns" style="display:none; flex-direction:column; gap:12px; margin-top:24px;">
            <button class="btn btn-primary" style="padding:16px;" onclick="passerCommande()">Commander →</button>
            <button class="btn btn-danger" onclick="viderPanier()">Vider le panier</button>
          </div>
        </div>
      </div>

      <!-- Mes Commandes (client) -->
      <div class="page" id="page-mescommandes">
        <div class="panel">
          <table>
            <thead><tr><th>#</th><th>Produits</th><th>Total (DT)</th><th>Date</th></tr></thead>
            <tbody id="mesCommandesBody"></tbody>
          </table>
          <p id="noMesCommandes" style="text-align:center; padding:24px;">Vous n'avez pas encore commandé.</p>
        </div>
      </div>

    </main>
  </div>
</div>

<!-- Recu Modal -->
<div class="modal-overlay recu" id="recuModal">
  <div class="modal">
    <h3 style="margin-bottom:16px;">🧾 Reçu</h3>
    <p style="font-size:13px; color:var(--text-muted); margin-bottom:16px;" id="recuClient"></p>
    <div id="recuLines"></div>
    <div class="recu-total" style="display:flex; justify-content:space-between; margin-top:16px; padding-top:16px; border-top:2px solid var(--surface-border);">
      <span style="font-weight:600;">Total</span>
      <span id="recuTotal" style="font-weight:800; color:var(--primary);"></span>
    </div>
    <div class="modal-actions" style="display:flex; gap:12px; margin-top:24px;">
      <button class="btn btn-primary" onclick="confirmerCommande()" style="flex:1;">Confirmer ✓</button>
      <button class="btn btn-danger" onclick="fermerModal()" style="flex:1;">Annuler</button>
    </div>
  </div>
</div>

<div class="toast-container" id="toastContainer"></div>
"""

with open('interface.html', 'r', encoding='utf-8') as f:
    content = f.read()

script_start = content.find('<script>')
if script_start == -1:
    print('No <script> tag found')
    sys.exit(1)

js_content = content[script_start:]

with open('interface.html', 'w', encoding='utf-8') as f:
    f.write(new_html + js_content)
print('Rewrote interface.html')
