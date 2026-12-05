import { Component, NgZone, OnDestroy, OnInit, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { Api } from '../api';

@Component({
  selector: 'app-analytics',
  imports: [DecimalPipe],
  templateUrl: './analytics.html',
  styleUrl: './analytics.css'
})
export class Analytics implements OnInit, OnDestroy {
  count = signal(0);
  total = signal(0);
  history = signal<{ count: number; total: number }[]>([]);
  private source?: EventSource;

  constructor(private api: Api, private zone: NgZone) {}

  ngOnInit(): void {
    this.source = new EventSource(this.api.analyticsStreamUrl());
    this.source.onmessage = event => this.zone.run(() => {
      const data = JSON.parse(event.data);
      this.count.set(data.count);
      this.total.set(data.total);
      this.history.update(h => [...h, { count: data.count, total: data.total }].slice(-30));
    });
  }

  ngOnDestroy(): void {
    this.source?.close();
  }

  maxTotal(): number {
    return Math.max(1, ...this.history().map(h => h.total));
  }
}
