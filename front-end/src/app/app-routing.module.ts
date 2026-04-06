import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { WorkerListComponent } from './components/worker-list/worker-list.component';
import { WorkerFormComponent } from './components/worker-form/worker-form.component';

const routes: Routes = [
  { path: '', redirectTo: 'workers', pathMatch: 'full' },
  { path: 'workers', component: WorkerListComponent },
  { path: 'workers/new', component: WorkerFormComponent },
  { path: 'workers/:id/edit', component: WorkerFormComponent }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
