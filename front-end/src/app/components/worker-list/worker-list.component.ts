import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { WorkerService } from '../../services/worker.service';
import { Worker } from '../../models/worker.model';

@Component({
  selector: 'app-worker-list',
  templateUrl: './worker-list.component.html',
  standalone: true,
  imports: [CommonModule]
})
export class WorkerListComponent implements OnInit {
  workers: Worker[] = [];
  loading = false;
  error = '';

  constructor(private service: WorkerService, private router: Router) { }

  ngOnInit(): void {
    this.load();
  }

  load() {
    this.loading = true;
    this.service.list().subscribe({
      next: data => { this.workers = data; this.loading = false; },
      error: err => { this.error = err?.error?.message || err.message || 'Erro ao carregar'; this.loading = false; }
    });
  }

  create() {
    this.router.navigate(['/workers/new']);
  }

  edit(w: Worker) {
    this.router.navigate([`/workers/${w.id}/edit`]);
  }

  remove(w: Worker) {
    if (!confirm(`Confirma exclusão de ${w.nome}?`)) return;
    this.service.delete(w.id!).subscribe({ next: () => this.load(), error: e => alert(e?.error?.message || 'Erro ao excluir') });
  }

  calcInss(w: Worker) {
    this.service.calcularInss(w.id!).subscribe({ next: value => alert(`INSS de ${w.nome}: ${value}`), error: e => alert(e?.error?.message || 'Erro ao calcular INSS') });
  }
}
