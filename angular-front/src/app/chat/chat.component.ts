import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../services/api.service';

interface Message { from: 'user' | 'agent'; text: string; }

/** Client web de l'agent IA (passe par la gateway, route /chat). */
@Component({
  selector: 'app-chat',
  imports: [FormsModule],
  template: `
    <h2>Assistant IA</h2>
    <p>Exemples : « Quels produits ont moins de 10 unités en stock ? », « Donne-moi le total de la facture 1. »</p>
    <div class="card chat">
      @for (m of messages; track $index) {
        <div class="msg" [class.user]="m.from === 'user'" [class.agent]="m.from === 'agent'">{{ m.text }}</div>
      }
      @if (loading) { <div class="msg agent">…</div> }
    </div>
    <form class="row" (ngSubmit)="send()">
      <input name="question" [(ngModel)]="question" placeholder="Votre question" autocomplete="off">
      <button type="submit" [disabled]="loading || !question.trim()">Envoyer</button>
    </form>
  `
})
export class ChatComponent {
  private api = inject(ApiService);
  private conversationId = 'web-' + Math.random().toString(36).slice(2);
  messages: Message[] = [];
  question = '';
  loading = false;

  send(): void {
    const q = this.question.trim();
    if (!q) return;
    this.messages.push({ from: 'user', text: q });
    this.question = '';
    this.loading = true;
    this.api.askAgent(q, this.conversationId).subscribe({
      next: answer => { this.messages.push({ from: 'agent', text: answer }); this.loading = false; },
      error: () => { this.messages.push({ from: 'agent', text: 'Agent injoignable.' }); this.loading = false; }
    });
  }
}
