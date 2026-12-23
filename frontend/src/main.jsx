import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';

import Home from './Home.jsx';
import './styles.css';

// Put our Home screen inside the empty <div id="root"> in index.html
createRoot(document.getElementById('root')).render(
  <StrictMode>
    <Home />
  </StrictMode>,
);
