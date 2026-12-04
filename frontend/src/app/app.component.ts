import { Component } from '@angular/core';
import { PainelComponent } from './painel/painel.component';

@Component({
  selector: 'app-root',
  imports: [PainelComponent],
  template: '<app-painel />',
})
export class AppComponent {}
