import { Component, computed, linkedSignal, model } from '@angular/core';
import { DateField } from '../../../shared/components/date-field/date-field';
import { daysInRange, MAX_RANGE_DAYS } from '../../../shared/utils/date.utils';

@Component({
  selector: 'cash-date-filter',
  imports: [DateField],
  templateUrl: './cash-date-filter.html',
  host: { class: 'block' },
})
export class CashDateFilter {
  // Fechas en formato yyyy-MM-dd
  from = model.required<string>();
  to = model.required<string>();

  // Lo que se ve en los campos. Solo llega al filtro (y se piden datos) si el rango es valido;
  // si el filtro cambia desde afuera o por un atajo, el borrador vuelve a tomar esas fechas
  protected draftFrom = linkedSignal(() => this.from());
  protected draftTo = linkedSignal(() => this.to());

  // Mensaje del rango invalido (null = rango valido)
  protected rangeError = computed(() => {
    const days = daysInRange(this.draftFrom(), this.draftTo());
    if (days === null) return null;
    if (days < 1) return '«Desde» no puede ser posterior a «Hasta»';
    if (days > MAX_RANGE_DAYS) return `El rango no puede superar los ${MAX_RANGE_DAYS} días`;
    return null;
  });

  protected changeFrom(from: string) {
    this.draftFrom.set(from);
    this.apply();
  }

  protected changeTo(to: string) {
    this.draftTo.set(to);
    this.apply();
  }

  // Atajo: solo el dia de hoy
  setToday() {
    this.setLastDays(1);
  }

  // Atajo: los ultimos 'days' dias, incluyendo hoy. Pasa por el borrador para que tambien
  // descarte un rango invalido aunque el filtro ya tuviera esas fechas
  setLastDays(days: number) {
    const start = new Date();
    start.setDate(start.getDate() - (days - 1));
    this.draftFrom.set(this.toIsoDate(start));
    this.draftTo.set(this.toIsoDate(new Date()));
    this.apply();
  }

  // Pasa el borrador al filtro solo si el rango es valido
  private apply() {
    if (this.rangeError()) return;
    this.from.set(this.draftFrom());
    this.to.set(this.draftTo());
  }

  // Formatea una fecha como yyyy-MM-dd, en horario local
  private toIsoDate(date: Date): string {
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${date.getFullYear()}-${month}-${day}`;
  }
}
