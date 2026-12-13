import { Component, input } from '@angular/core';
import { PANEL, Sesion } from '../../models/sesion';

@Component({
  selector: 'app-navbar',
  templateUrl: './navbar.html',
})
export class Navbar {
  readonly panel = PANEL;
  readonly sesion = input.required<Sesion>();
}
