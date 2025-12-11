import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Empleado } from '../models/empleado.model';

@Component({
  selector: 'app-edit-user',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './edit-user.component.html',
})
export class EditUserComponent {
  @Input() user!: Empleado;
  @Output() save = new EventEmitter<Empleado>();
  @Output() cancel = new EventEmitter<void>();

  onSave() {
    this.save.emit(this.user);
  }

  onCancel() {
    this.cancel.emit();
  }
}


