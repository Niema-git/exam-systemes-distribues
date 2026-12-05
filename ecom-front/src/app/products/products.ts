import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api } from '../api';

@Component({
  selector: 'app-products',
  imports: [FormsModule],
  templateUrl: './products.html',
  styleUrl: './products.css'
})
export class Products implements OnInit {
  products = signal<any[]>([]);
  categories = signal<any[]>([]);
  error = signal('');
  categoryForm = { name: '', description: '' };
  productForm = { name: '', price: 0, quantity: 0, categoryId: '' };

  constructor(private api: Api) {}

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.api.categories().subscribe({ next: data => this.categories.set(data), error: err => this.error.set(err.message) });
    this.api.products().subscribe({ next: data => this.products.set(data), error: err => this.error.set(err.message) });
  }

  saveCategory(): void {
    this.api.createCategory(this.categoryForm).subscribe({
      next: () => {
        this.categoryForm = { name: '', description: '' };
        setTimeout(() => this.load(), 500);
      },
      error: err => this.error.set(err.error || err.message)
    });
  }

  saveProduct(): void {
    this.api.createProduct(this.productForm).subscribe({
      next: () => {
        this.productForm = { name: '', price: 0, quantity: 0, categoryId: '' };
        setTimeout(() => this.load(), 500);
      },
      error: err => this.error.set(err.error || err.message)
    });
  }
}
