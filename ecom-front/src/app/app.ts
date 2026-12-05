import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import Keycloak from 'keycloak-js';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  private keycloak = inject(Keycloak);
  username = this.keycloak.tokenParsed?.['preferred_username'] ?? '';

  logout(): void {
    this.keycloak.logout({ redirectUri: window.location.origin });
  }
}
