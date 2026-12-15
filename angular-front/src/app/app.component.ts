import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <nav>
      <span class="brand">Facturation</span>
      <a routerLink="/customers" routerLinkActive="active">Clients</a>
      <a routerLink="/products" routerLinkActive="active">Produits</a>
      <a routerLink="/chat" routerLinkActive="active">Assistant IA</a>
    </nav>
    <main><router-outlet /></main>
  `
})
export class AppComponent {}
