import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../environments/environment';

@Injectable({ providedIn: 'root' })
export class Api {
  private readonly url = environment.gatewayUrl;

  constructor(private http: HttpClient) {}

  customers(): Observable<any[]> {
    return this.http.get<any[]>(`${this.url}/customer-service/queries/customers`);
  }

  createCustomer(customer: any): Observable<string> {
    return this.http.post(`${this.url}/customer-service/commands/customers`, customer, { responseType: 'text' });
  }

  categories(): Observable<any[]> {
    return this.http.get<any[]>(`${this.url}/inventory-service/queries/categories`);
  }

  createCategory(category: any): Observable<string> {
    return this.http.post(`${this.url}/inventory-service/commands/categories`, category, { responseType: 'text' });
  }

  products(): Observable<any[]> {
    return this.http.get<any[]>(`${this.url}/inventory-service/queries/products`);
  }

  createProduct(product: any): Observable<string> {
    return this.http.post(`${this.url}/inventory-service/commands/products`, product, { responseType: 'text' });
  }

  orders(): Observable<any[]> {
    return this.http.get<any[]>(`${this.url}/order-service/queries/orders`);
  }

  createOrder(order: any): Observable<string> {
    return this.http.post(`${this.url}/order-service/commands/orders`, order, { responseType: 'text' });
  }

  updateOrderStatus(id: string, status: string): Observable<string> {
    return this.http.put(`${this.url}/order-service/commands/orders/${id}/status/${status}`, {}, { responseType: 'text' });
  }

  analyticsStreamUrl(): string {
    return `${this.url}/analytics-service/stream`;
  }
}
