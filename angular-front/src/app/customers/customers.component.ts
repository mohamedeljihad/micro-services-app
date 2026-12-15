import { Component, OnInit, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ApiService, Customer } from '../services/api.service';

@Component({
  selector: 'app-customers',
  imports: [RouterLink],
  template: `
    <h2>Clients</h2>
    @if (error) { <p class="error">{{ error }}</p> }
    <table>
      <tr><th>ID</th><th>Nom</th><th>E-mail</th><th></th></tr>
      @for (c of customers; track c.id) {
        <tr>
          <td>{{ c.id }}</td><td>{{ c.name }}</td><td>{{ c.email }}</td>
          <td><a class="btn" [routerLink]="['/bills', c.id]">Factures</a></td>
        </tr>
      }
    </table>
  `
})
export class CustomersComponent implements OnInit {
  private api = inject(ApiService);
  customers: Customer[] = [];
  error = '';

  ngOnInit(): void {
    this.api.getCustomers().subscribe({
      next: data => this.customers = data,
      error: () => this.error = 'customer-service injoignable via la gateway'
    });
  }
}
