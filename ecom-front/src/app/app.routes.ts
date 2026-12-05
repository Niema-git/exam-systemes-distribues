import { Routes } from '@angular/router';
import { Customers } from './customers/customers';
import { Products } from './products/products';
import { Orders } from './orders/orders';
import { Analytics } from './analytics/analytics';

export const routes: Routes = [
  { path: 'customers', component: Customers },
  { path: 'products', component: Products },
  { path: 'orders', component: Orders },
  { path: 'analytics', component: Analytics },
  { path: '', redirectTo: 'customers', pathMatch: 'full' }
];
