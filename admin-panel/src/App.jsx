import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import Layout from './components/Layout';
import Dashboard from './pages/Dashboard';
import Recipes from './pages/Recipes';
import RecipeEditor from './pages/RecipeEditor';
import SearchRankings from './pages/SearchRankings';
import Settings from './pages/Settings';

function App() {
  return (
    <Router>
      <Routes>
        <Route path="/" element={<Layout />}>
          <Route index element={<Dashboard />} />
          <Route path="recipes" element={<Recipes />} />
          <Route path="recipes/new" element={<RecipeEditor />} />
          <Route path="recipes/edit/:id" element={<RecipeEditor />} />
          <Route path="search-ranks" element={<SearchRankings />} />
          <Route path="settings" element={<Settings />} />
        </Route>
      </Routes>
    </Router>
  );
}

export default App;
