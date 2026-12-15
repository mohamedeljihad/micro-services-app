import { Component, OnInit, inject } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { DatePipe, DecimalPipe } from '@angular/common';
import { ApiService, Bill } from '../services/api.service';

@Component({
  selector: 'app-bill-details',
  imports: [DatePipe, DecimalPipe],
  template: `
    @if (error) { <p class="error">{{ error }}</p> }
    @if (bill) {
      <h2>Facture n° {{ bill.id }}</h2>
      <div class="card">
        <b>Client :</b> {{ bill.customer?.name }} ({{ bill.customer?.email }})<br>
        <b>Date :</b> {{ bill.billingDate | date:'dd/MM/yyyy HH:mm' }}
      </div>
      <table>
        <tr><th>Produit</th><th>Prix unitaire</th><th>Quantité</th><th>Montant (MAD)</th></tr>
        @for (item of bill.productItems; track item.id) {
          <tr>
            <td>{{ item.product?.name }}</td>
            <td class="num">{{ item.unitPrice | number:'1.2-2' }}</td>
            <td class="num">{{ item.quantity }}</td>
            <td class="num">{{ item.quantity * item.unitPrice | number:'1.2-2' }}</td>
          </tr>
        }
        <tr><td colspan="3"><b>Total</b></td><td class="num"><b>{{ total() | number:'1.2-2' }}</b></td></tr>
      </table>
    }
  `
})
export class BillDetailsComponent implements OnInit {
  private api = inject(ApiService);
  private route = inject(ActivatedRoute);
  bill?: Bill;
  error = '';

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.api.getBill(id).subscribe({
      next: data => this.bill = data,
      error: () => this.error = 'Facture introuvable ou billing-service injoignable'
    });
  }

  total(): number {
    return this.bill ? this.bill.productItems.reduce((s, i) => s + i.quantity * i.unitPrice, 0) : 0;
  }
}
