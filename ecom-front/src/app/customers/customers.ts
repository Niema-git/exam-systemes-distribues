import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api } from '../api';

@Component({
  selector: 'app-customers',
  imports: [FormsModule],
  templateUrl: './customers.html',
  styleUrl: './customers.css'
})
export class Customers implements OnInit {
  customers = signal<any[]>([]);
  error = signal('');
  form = { name: '', address: '', email: '', phone: '' };

  constructor(private api: Api) {}

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.api.customers().subscribe({
      next: data => this.customers.set(data),
      error: err => this.error.set(err.message)
    });
  }

  save(): void {
    this.api.createCustomer(this.form).subscribe({
      next: () => {
        this.form = { name: '', address: '', email: '', phone: '' };
        setTimeout(() => this.load(), 500);
      },
      error: err => this.error.set(err.error || err.message)
    });
  }
}
