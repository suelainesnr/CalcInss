import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { WorkerService } from '../../services/worker.service';
import { Worker } from '../../models/worker.model';

@Component({
  selector: 'app-worker-form',
  templateUrl: './worker-form.component.html',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule]
})
export class WorkerFormComponent implements OnInit {
  form: FormGroup;
  id?: number;
  loading = false;
  error = '';

  constructor(private fb: FormBuilder,
              private service: WorkerService,
              private route: ActivatedRoute,
              private router: Router) {
    this.form = this.fb.group({
      nome: ['', [Validators.required, Validators.minLength(1)]],
      salario: [0, [Validators.required, Validators.min(0)]]
    });
  }

  ngOnInit(): void {
    this.id = this.route.snapshot.params['id'] ? +this.route.snapshot.params['id'] : undefined;
    if (this.id) {
      this.loading = true;
      this.service.getById(this.id).subscribe({ next: w => { this.form.patchValue(w); this.loading = false; }, error: e => { this.error = e?.error?.message || e.message; this.loading = false; } });
    }
  }

  submit() {
    if (this.form.invalid) return;
    const payload: Partial<Worker> = this.form.value;
    if (this.id) {
      this.service.update(this.id, payload).subscribe({ next: () => this.router.navigate(['/workers']), error: e => alert(e?.error?.message || 'Erro ao atualizar') });
    } else {
      this.service.create(payload).subscribe({ next: () => this.router.navigate(['/workers']), error: e => alert(e?.error?.message || 'Erro ao criar') });
    }
  }

  cancel() {
    this.router.navigate(['/workers']);
  }
}
