import { Component, OnInit, inject } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { DatePipe, DecimalPipe } from '@angular/common';
import { ApiService, Bill } from '../services/api.service';

@Component({
  selector: 'app-bills',
  imports: [RouterLink, DatePipe, DecimalPipe],
  template: `
    <h2>Factures{{ bills.length ? ' de ' + bills[0].customer?.name : '' }}</h2>
    @if (error) { <p class="error">{{ error }}</p> }
    <table>
      <tr><th>N°</th><th>Date</th><th>Lignes</th><th>Total (MAD)</th><th></th></tr>
      @for (b of bills; track b.id) {
        <tr>
          <td>{{ b.id }}</td><td>{{ b.billingDate | date:'dd/MM/yyyy HH:mm' }}</td>
          <td class="num">{{ b.productItems.length }}</td>
          <td class="num">{{ total(b) | number:'1.2-2' }}</td>
          <td><a class="btn" [routerLink]="['/bill', b.id]">Détails</a></td>
        </tr>
      }
    </table>
  `
})
export class BillsComponent implements OnInit {
  private api = inject(ApiService);
  private route = inject(ActivatedRoute);
  bills: Bill[] = [];
  error = '';

  ngOnInit(): void {
    const customerId = Number(this.route.snapshot.paramMap.get('customerId'));
    this.api.getCustomerBills(customerId).subscribe({
      next: data => this.bills = data,
      error: () => this.error = 'billing-service injoignable via la gateway'
    });
  }

  total(bill: Bill): number {
    return bill.productItems.reduce((sum, item) => sum + item.quantity * item.unitPrice, 0);
  }
}
