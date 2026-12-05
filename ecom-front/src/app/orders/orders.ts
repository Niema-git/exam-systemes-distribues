import { Component, OnInit, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Api } from '../api';

@Component({
  selector: 'app-orders',
  imports: [FormsModule, DatePipe, DecimalPipe],
  templateUrl: './orders.html',
  styleUrl: './orders.css'
})
export class Orders implements OnInit {
  orders = signal<any[]>([]);
  customers = signal<any[]>([]);
  products = signal<any[]>([]);
  error = signal('');
  statuses = ['ACTIVATED', 'IN_PREPARATION', 'SHIPPED', 'DELIVERED', 'ABANDONED'];
  form = { customerId: '', deliveryDate: '', deliveryAddress: '', productId: '', quantity: 1, discount: 0 };

  constructor(private api: Api) {}

  ngOnInit(): void {
    this.api.customers().subscribe({ next: data => this.customers.set(data) });
    this.api.products().subscribe({ next: data => this.products.set(data) });
    this.load();
  }

  load(): void {
    this.api.orders().subscribe({
      next: data => this.orders.set(data),
      error: err => this.error.set(err.message)
    });
  }

  customerName(id: string): string {
    return this.customers().find(c => c.id === id)?.name ?? id;
  }

  productName(id: string): string {
    return this.products().find(p => p.id === id)?.name ?? id;
  }

  save(): void {
    const product = this.products().find(p => p.id === this.form.productId);
    const order = {
      customerId: this.form.customerId,
      deliveryDate: this.form.deliveryDate ? new Date(this.form.deliveryDate) : null,
      deliveryAddress: this.form.deliveryAddress,
      lines: [{
        productId: this.form.productId,
        quantity: this.form.quantity,
        unitPrice: product?.price ?? 0,
        discount: this.form.discount
      }]
    };
    this.api.createOrder(order).subscribe({
      next: () => {
        this.error.set('');
        setTimeout(() => this.load(), 500);
      },
      error: err => this.error.set(err.error || err.message)
    });
  }

  changeStatus(order: any, status: string): void {
    this.api.updateOrderStatus(order.id, status).subscribe({
      next: () => {
        this.error.set('');
        setTimeout(() => this.load(), 500);
      },
      error: err => this.error.set(err.error || err.message)
    });
  }
}
