import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { BarChart, Bar, XAxis, YAxis, Tooltip, PieChart, Pie, Cell, ResponsiveContainer, Legend } from 'recharts';
import './App.css';

const API = 'https://laughing-happiness-pwpr4qw6g5rh7gjr-8080.app.github.dev/api/sneakers';
const COLORS = ['#0088FE','#00C49F','#FFBB28','#FF8042','#A28CFE','#FF6B6B','#4ECDC4','#45B7D1'];

export default function App() {
  const [sneakers, setSneakers] = useState([]);
  const [filtered, setFiltered] = useState([]);
  const [brand, setBrand] = useState('All');
  const [maxPrice, setMaxPrice] = useState(500);
  const [minRating, setMinRating] = useState(0);
  const [loading, setLoading] = useState(true);
  const [scraping, setScraping] = useState(false);
  const [lastUpdated, setLastUpdated] = useState('');

  useEffect(() => { fetchSneakers(); }, []);

  useEffect(() => {
    let data = sneakers;
    if (brand !== 'All') data = data.filter(s => s.brand === brand);
    data = data.filter(s => s.price <= maxPrice && s.rating >= minRating);
    setFiltered(data);
  }, [sneakers, brand, maxPrice, minRating]);

  const fetchSneakers = async () => {
    try {
      setLoading(true);
      const res = await axios.get(`${API}/latest`);
      setSneakers(res.data);
      setLastUpdated(new Date().toLocaleTimeString());
    } catch (e) {
      console.error('Failed to fetch:', e);
    } finally {
      setLoading(false);
    }
  };

  const triggerScrape = async () => {
    try {
      setScraping(true);
      await axios.post(`${API}/scrape`);
      setTimeout(fetchSneakers, 3000);
    } catch (e) {
      console.error('Scrape failed:', e);
    } finally {
      setScraping(false);
    }
  };

  const brands = ['All', ...new Set(sneakers.map(s => s.brand).filter(Boolean))];

  const brandData = brands.filter(b => b !== 'All').map(b => ({
    name: b,
    count: sneakers.filter(s => s.brand === b).length
  })).sort((a, b) => b.count - a.count);

  const priceRanges = [
    { range: '$0-40', count: sneakers.filter(s => s.price <= 40).length },
    { range: '$40-70', count: sneakers.filter(s => s.price > 40 && s.price <= 70).length },
    { range: '$70-100', count: sneakers.filter(s => s.price > 70 && s.price <= 100).length },
    { range: '$100-150', count: sneakers.filter(s => s.price > 100 && s.price <= 150).length },
    { range: '$150+', count: sneakers.filter(s => s.price > 150).length },
  ];

  return (
    <div className="app">
      <header className="header">
        <div>
          <h1>🥾 Sneaker Market Dashboard</h1>
          <p>Tracking {sneakers.length} sneakers • Last updated: {lastUpdated}</p>
        </div>
        <button className="scrape-btn" onClick={triggerScrape} disabled={scraping}>
          {scraping ? '⏳ Scraping...' : '🔄 Refresh Data'}
        </button>
      </header>

      {loading ? (
        <div className="loading">⏳ Loading sneaker data...</div>
      ) : (
        <>
          <div className="stats-row">
            <div className="stat-card">🥾 <strong>{sneakers.length}</strong> Total Sneakers</div>
            <div className="stat-card">🏷️ <strong>{brands.length - 1}</strong> Brands</div>
            <div className="stat-card">💰 Avg Price: <strong>${sneakers.length ? Math.round(sneakers.reduce((a,b) => a + b.price, 0) / sneakers.length).toLocaleString() : 0}</strong></div>
            <div className="stat-card">⭐ Avg Rating: <strong>{sneakers.length ? (sneakers.reduce((a,b) => a + b.rating, 0) / sneakers.length).toFixed(1) : 0}</strong></div>
          </div>

          <div className="charts-row">
            <div className="chart-box">
              <h3>Brand Distribution</h3>
              <ResponsiveContainer width="100%" height={250}>
                <PieChart>
                  <Pie data={brandData} dataKey="count" nameKey="name" outerRadius={90} label={({name, count}) => `${name}(${count})`}>
                    {brandData.map((_, i) => <Cell key={i} fill={COLORS[i % COLORS.length]} />)}
                  </Pie>
                  <Tooltip />
                </PieChart>
              </ResponsiveContainer>
            </div>
            <div className="chart-box">
              <h3>Price Range Distribution</h3>
              <ResponsiveContainer width="100%" height={250}>
                <BarChart data={priceRanges}>
                  <XAxis dataKey="range" />
                  <YAxis />
                  <Tooltip />
                  <Bar dataKey="count" fill="#0088FE" radius={[6,6,0,0]} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          </div>

          <div className="filters">
            <h3>🔍 Filters</h3>
            <div className="filter-row">
              <label>Brand:
                <select value={brand} onChange={e => setBrand(e.target.value)}>
                  {brands.map(b => <option key={b}>{b}</option>)}
                </select>
              </label>
              <label>Max Price: ${maxPrice.toLocaleString()}
                <input type="range" min="0" max="500" step="5"
                  value={maxPrice} onChange={e => setMaxPrice(Number(e.target.value))} />
              </label>
              <label>Min Rating: {minRating}⭐
                <input type="range" min="0" max="5" step="0.5"
                  value={minRating} onChange={e => setMinRating(Number(e.target.value))} />
              </label>
              <span className="result-count">{filtered.length} results</span>
            </div>
          </div>

          <div className="table-box">
            <h3>📋 Sneaker Listings ({filtered.length})</h3>
            <table>
              <thead>
                <tr>
                  <th>#</th>
                  <th>Product Name</th>
                  <th>Brand</th>
                  <th>Price</th>
                  <th>Rating</th>
                  <th>Website</th>
                  <th>Link</th>
                </tr>
              </thead>
              <tbody>
                {filtered.map((s, i) => (
                  <tr key={s.id}>
                    <td>{i + 1}</td>
                    <td>{s.productName}</td>
                    <td><span className="brand-badge">{s.brand}</span></td>
                    <td className="price">${s.price?.toLocaleString()}</td>
                    <td>{s.rating > 0 ? `⭐ ${s.rating}` : 'N/A'}</td>
                    <td>{s.website}</td>
                    <td><a href={s.productUrl} target="_blank" rel="noreferrer">🔗 View</a></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </>
      )}
    </div>
  );
}
