import React from 'react';
import PublicHeader from './components/PublicHeader';
import Hero from './components/Hero';
import Statistics from './components/Statistics';
import Services from './components/Services';
import AIFeatures from './components/AIFeatures';
import Doctors from './components/Doctors';
import PublicFooter from './components/PublicFooter';
import './PublicPage.css';

const PublicPage = () => {
  return (
    <div className="public-page-wrapper">
      <PublicHeader />
      <Hero />
      <Statistics />
      <Services />
      <AIFeatures />
      <Doctors />
      <PublicFooter />
    </div>
  );
};

export default PublicPage;
