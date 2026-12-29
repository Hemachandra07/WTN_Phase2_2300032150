import React, { useEffect, useRef, useState } from 'react';

export function EventsAndRefsDemo() {
  const [name, setName] = useState('');
  const [submitted, setSubmitted] = useState('');
  const inputRef = useRef(null);
  const boxRef = useRef(null);

  const handleSubmit = (e) => {
    e.preventDefault();
    setSubmitted(`Submitted: ${inputRef.current?.value || name}`);
    if (boxRef.current) boxRef.current.style.borderColor = '#2563eb';
  };

  return (
    <form onSubmit={handleSubmit}>
      <input
        ref={inputRef}
        value={name}
        onChange={(e) => setName(e.target.value)}
        placeholder="Type student name"
      />
      <button type="button" onClick={() => inputRef.current?.focus()}>Focus Input</button>
      <button type="submit">Submit</button>
      <div ref={boxRef} style={{ border: '2px solid #cbd5e1', padding: 8, marginTop: 8 }}>
        {submitted || 'Waiting for submission...'}
      </div>
    </form>
  );
}

export class ClassLifecycleDemo extends React.Component {
  state = { count: 0 };

  componentDidMount() {
    console.log('[Class] componentDidMount');
  }

  componentDidUpdate(prevProps, prevState) {
    if (prevState.count !== this.state.count) {
      console.log(`[Class] componentDidUpdate: ${prevState.count} -> ${this.state.count}`);
    }
  }

  componentWillUnmount() {
    console.log('[Class] componentWillUnmount');
  }

  render() {
    return (
      <button onClick={() => this.setState((s) => ({ count: s.count + 1 }))}>
        Class Count: {this.state.count}
      </button>
    );
  }
}

export function EffectLifecycleDemo() {
  const [count, setCount] = useState(0);

  useEffect(() => {
    console.log('[Hook] Mounted (equivalent to componentDidMount)');
    return () => console.log('[Hook] Unmounted (equivalent to componentWillUnmount)');
  }, []);

  useEffect(() => {
    console.log(`[Hook] Count updated to ${count} (equivalent to componentDidUpdate)`);
  }, [count]);

  return <button onClick={() => setCount((c) => c + 1)}>Hook Count: {count}</button>;
}
