import { Component, OnInit, inject } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { ApiService, Product } from '../services/api.service';

@Component({
  selector: 'app-products',
  imports: [DecimalPipe],
  template: `
    <h2>Produits</h2>
    @if (error) { <p class="error">{{ error }}</p> }
    <table>
      <tr><th>ID</th><th>Nom</th><th>Prix (MAD)</th><th>Stock</th></tr>
      @for (p of products; track p.id) {
        <tr>
          <td>{{ p.id }}</td><td>{{ p.name }}</td>
          <td class="num">{{ p.price | number:'1.2-2' }}</td><td class="num">{{ p.quantity }}</td>
        </tr>
      }
    </table>
  `
})
export class ProductsComponent implements OnInit {
  private api = inject(ApiService);
  products: Product[] = [];
  error = '';

  ngOnInit(): void {
    this.api.getProducts().subscribe({
      next: data => this.products = data,
      error: () => this.error = 'inventory-service injoignable via la gateway'
    });
  }
}
