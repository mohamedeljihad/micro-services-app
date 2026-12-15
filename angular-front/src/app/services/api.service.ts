import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, map } from 'rxjs';

/** Toutes les requêtes passent par la gateway (port 8888). */
export const GATEWAY_URL = 'http://localhost:8888';

export interface Customer { id: number; name: string; email: string; }
export interface Product { id: string; name: string; price: number; quantity: number; }
export interface ProductItem { id: number; productId: string; quantity: number; unitPrice: number; amount: number; product?: Product; }
export interface Bill { id: number; billingDate: string; customerId: number; customer?: Customer; productItems: ProductItem[]; }

@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);

  getCustomers(): Observable<Customer[]> {
    return this.http.get<any>(`${GATEWAY_URL}/api/customers`)
      .pipe(map(page => page._embedded.customers as Customer[]));
  }

  getProducts(): Observable<Product[]> {
    return this.http.get<any>(`${GATEWAY_URL}/api/products`)
      .pipe(map(page => page._embedded.products as Product[]));
  }

  getCustomerBills(customerId: number): Observable<Bill[]> {
    return this.http.get<Bill[]>(`${GATEWAY_URL}/api/fullBill/customer/${customerId}`);
  }

  getBill(id: number): Observable<Bill> {
    return this.http.get<Bill>(`${GATEWAY_URL}/api/fullBill/${id}`);
  }

  askAgent(query: string, conversationId: string): Observable<string> {
    const params = new HttpParams().set('query', query).set('conversationId', conversationId);
    return this.http.get(`${GATEWAY_URL}/chat`, { params, responseType: 'text' });
  }
}
