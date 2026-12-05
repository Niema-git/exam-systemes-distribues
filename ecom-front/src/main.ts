import { bootstrapApplication } from '@angular/platform-browser';
import Keycloak from 'keycloak-js';
import { appConfig } from './app/app.config';
import { App } from './app/app';
import { environment } from './environments/environment';

const keycloak = new Keycloak({
  url: environment.keycloakUrl,
  realm: 'ecom-realm',
  clientId: 'ecom-front'
});

keycloak.init({ onLoad: 'login-required', pkceMethod: 'S256', checkLoginIframe: false })
  .then(() => bootstrapApplication(App, {
    ...appConfig,
    providers: [...appConfig.providers, { provide: Keycloak, useValue: keycloak }]
  }))
  .catch(err => console.error(err));
