import {
  AfterContentChecked,
  AfterContentInit,
  AfterViewChecked,
  AfterViewInit,
  Component,
  DoCheck,
  Input,
  OnChanges,
  OnDestroy,
  OnInit,
  SimpleChanges,
} from '@angular/core';

@Component({
  selector: 'app-lifecycle-demo',
  standalone: true,
  template: `
    <h3>Lifecycle Demo – Student: {{ studentName }}</h3>
    <p>Loaded records: {{ records.length }}</p>
  `,
})
export class LifecycleDemoComponent
  implements OnChanges, OnInit, DoCheck, AfterContentInit, AfterContentChecked, AfterViewInit, AfterViewChecked, OnDestroy
{
  @Input() studentName = 'Aarav';
  records: string[] = [];
  private timerId?: ReturnType<typeof setInterval>;

  ngOnChanges(changes: SimpleChanges): void {
    console.log('1. ngOnChanges()', changes);
  }

  ngOnInit(): void {
    console.log('2. ngOnInit() - loading student records');
    this.records = ['Aarav', 'Priya', 'Rohan'];
    this.timerId = setInterval(() => console.log('[tick] heartbeat'), 60000);
  }

  ngDoCheck(): void { console.log('3. ngDoCheck()'); }
  ngAfterContentInit(): void { console.log('4. ngAfterContentInit()'); }
  ngAfterContentChecked(): void { console.log('5. ngAfterContentChecked()'); }
  ngAfterViewInit(): void { console.log('6. ngAfterViewInit()'); }
  ngAfterViewChecked(): void { console.log('7. ngAfterViewChecked()'); }

  ngOnDestroy(): void {
    console.log('8. ngOnDestroy() - cleaning up timer');
    if (this.timerId) clearInterval(this.timerId);
  }
}
