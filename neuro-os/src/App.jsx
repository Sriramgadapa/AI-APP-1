import React, { useState } from 'react';
import VoiceShell from './components/VoiceShell';
import BootSequence from './components/BootSequence';

function App() {
  // Always start with boot sequence (false = not booted yet)
  const [booted, setBooted] = useState(false);

  console.log("App render - booted:", booted); // Debug log

  return (
    <>
      {!booted ? (
        <BootSequence onComplete={() => setBooted(true)} />
      ) : (
        <VoiceShell />
      )}
    </>
  );
}

export default App;
