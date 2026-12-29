import { useEffect } from 'react';

export function withLogger(WrappedComponent) {
  function LoggedComponent(props) {
    useEffect(() => {
      console.log(`[withLogger] Mounted ${WrappedComponent.name || 'Component'} with props:`, props);
      return () => console.log(`[withLogger] Unmounted ${WrappedComponent.name || 'Component'}`);
    });
    return <WrappedComponent {...props} />;
  }
  LoggedComponent.displayName = `withLogger(${WrappedComponent.displayName || WrappedComponent.name || 'Component'})`;
  return LoggedComponent;
}
