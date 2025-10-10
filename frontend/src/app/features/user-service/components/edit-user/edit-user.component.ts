import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

export interface User {
  id: number;
  nombre: string;
  email: string;
  rol: string;
}

@Component({
  selector: 'app-edit-user',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './edit-user.component.html',
  styleUrls: ['./edit-user.component.scss']
})
export class EditUserComponent {
  @Input() user!: User;
  @Input() editableRole = true;
  @Output() save = new EventEmitter<User>();
  @Output() cancel = new EventEmitter<void>();

  editedUser: User = { id: 0, nombre: '', email: '', rol: '' };

  ngOnChanges() {
    if (this.user) {
      this.editedUser = { ...this.user };
    }
  }

  onSave() {
    this.save.emit(this.editedUser);
  }

  onCancel() {
    this.cancel.emit();
  }
}

