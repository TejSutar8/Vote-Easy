"""
Vote-Easy Analytics Module
===========================

This module connects to the PostgreSQL database and performs
analytics on voting data including:
- Vote count analysis
- Turnout analysis
- Candidate comparison
- Visual reports generation

Author: Vote-Easy Team
"""

import os
import pandas as pd
import numpy as np
import matplotlib.pyplot as plt
import seaborn as sns
import psycopg2
from datetime import datetime

# Set style for plots
sns.set_style("whitegrid")
plt.rcParams['figure.figsize'] = (12, 6)


class VoteEasyAnalytics:
    """
    Analytics class for Vote-Easy system
    Handles database connection and data analysis
    """

    def __init__(self, db_config=None):
        """
        Initialize analytics with database configuration
        
        Args:
            db_config (dict): Database configuration dictionary
        """
        if db_config is None:
            # Default configuration (use environment variables in production)
            db_config = {
                'host': os.getenv('DB_HOST', 'localhost'),
                'port': os.getenv('DB_PORT', '5432'),
                'database': os.getenv('DB_NAME', 'voteeasy_db'),
                'user': os.getenv('DB_USER', 'postgres'),
                'password': os.getenv('DB_PASSWORD', 'postgres')
            }
        
        self.db_config = db_config
        self.connection = None
        self.output_dir = 'analytics_output'
        
        # Create output directory if it doesn't exist
        os.makedirs(self.output_dir, exist_ok=True)
    
    def connect(self):
        """Establish database connection"""
        try:
            self.connection = psycopg2.connect(**self.db_config)
            print("✓ Database connection established successfully")
            return True
        except Exception as e:
            print(f"✗ Error connecting to database: {e}")
            return False
    
    def disconnect(self):
        """Close database connection"""
        if self.connection:
            self.connection.close()
            print("✓ Database connection closed")
    
    def get_elections_data(self):
        """
        Retrieve all elections data
        
        Returns:
            DataFrame: Elections data
        """
        query = """
        SELECT 
            id,
            title,
            description,
            start_date,
            end_date,
            is_active,
            created_at
        FROM elections
        ORDER BY created_at DESC
        """
        
        return pd.read_sql_query(query, self.connection)
    
    def get_candidates_data(self, election_id=None):
        """
        Retrieve candidates data
        
        Args:
            election_id (int): Filter by specific election (optional)
        
        Returns:
            DataFrame: Candidates data
        """
        query = """
        SELECT 
            c.id,
            c.name,
            c.party,
            c.description,
            c.election_id,
            e.title as election_title
        FROM candidates c
        JOIN elections e ON c.election_id = e.id
        """
        
        if election_id:
            query += f" WHERE c.election_id = {election_id}"
        
        return pd.read_sql_query(query, self.connection)
    
    def get_votes_data(self, election_id=None):
        """
        Retrieve votes data
        
        Args:
            election_id (int): Filter by specific election (optional)
        
        Returns:
            DataFrame: Votes data
        """
        query = """
        SELECT 
            v.id,
            v.user_id,
            v.election_id,
            v.candidate_id,
            v.voted_at,
            e.title as election_title,
            c.name as candidate_name,
            c.party as candidate_party
        FROM votes v
        JOIN elections e ON v.election_id = e.id
        JOIN candidates c ON v.candidate_id = c.id
        """
        
        if election_id:
            query += f" WHERE v.election_id = {election_id}"
        
        return pd.read_sql_query(query, self.connection)
    
    def get_election_results(self, election_id):
        """
        Get detailed results for a specific election
        
        Args:
            election_id (int): Election ID
        
        Returns:
            DataFrame: Election results with vote counts
        """
        query = f"""
        SELECT 
            c.id as candidate_id,
            c.name as candidate_name,
            c.party,
            COUNT(v.id) as vote_count
        FROM candidates c
        LEFT JOIN votes v ON c.id = v.candidate_id
        WHERE c.election_id = {election_id}
        GROUP BY c.id, c.name, c.party
        ORDER BY vote_count DESC
        """
        
        return pd.read_sql_query(query, self.connection)
    
    def get_voter_turnout(self, election_id):
        """
        Calculate voter turnout for an election
        
        Args:
            election_id (int): Election ID
        
        Returns:
            dict: Turnout statistics
        """
        # Get total voters
        total_voters_query = """
        SELECT COUNT(*) as total_voters
        FROM users
        WHERE role_id = (SELECT id FROM roles WHERE name = 'VOTER')
        """
        total_voters = pd.read_sql_query(total_voters_query, self.connection)['total_voters'][0]
        
        # Get votes cast
        votes_cast_query = f"""
        SELECT COUNT(DISTINCT user_id) as votes_cast
        FROM votes
        WHERE election_id = {election_id}
        """
        votes_cast = pd.read_sql_query(votes_cast_query, self.connection)['votes_cast'][0]
        
        turnout_percentage = (votes_cast / total_voters * 100) if total_voters > 0 else 0
        
        return {
            'total_voters': total_voters,
            'votes_cast': votes_cast,
            'turnout_percentage': round(turnout_percentage, 2)
        }
    
    def plot_election_results(self, election_id, save=True):
        """
        Create bar chart of election results
        
        Args:
            election_id (int): Election ID
            save (bool): Whether to save the plot
        """
        results = self.get_election_results(election_id)
        election = self.get_elections_data()
        election = election[election['id'] == election_id].iloc[0]
        
        plt.figure(figsize=(12, 6))
        bars = plt.bar(results['candidate_name'], results['vote_count'], 
                       color=sns.color_palette("viridis", len(results)))
        
        plt.title(f"Election Results: {election['title']}", fontsize=16, fontweight='bold')
        plt.xlabel('Candidate', fontsize=12)
        plt.ylabel('Vote Count', fontsize=12)
        plt.xticks(rotation=45, ha='right')
        
        # Add value labels on bars
        for bar in bars:
            height = bar.get_height()
            plt.text(bar.get_x() + bar.get_width()/2., height,
                    f'{int(height)}',
                    ha='center', va='bottom', fontweight='bold')
        
        plt.tight_layout()
        
        if save:
            filename = f"{self.output_dir}/election_{election_id}_results.png"
            plt.savefig(filename, dpi=300, bbox_inches='tight')
            print(f"✓ Chart saved: {filename}")
        
        plt.show()
    
    def plot_candidate_comparison(self, election_id, save=True):
        """
        Create pie chart showing vote distribution
        
        Args:
            election_id (int): Election ID
            save (bool): Whether to save the plot
        """
        results = self.get_election_results(election_id)
        election = self.get_elections_data()
        election = election[election['id'] == election_id].iloc[0]
        
        # Filter out candidates with zero votes
        results = results[results['vote_count'] > 0]
        
        if len(results) == 0:
            print("No votes cast yet for this election")
            return
        
        plt.figure(figsize=(10, 8))
        colors = sns.color_palette("Set3", len(results))
        
        wedges, texts, autotexts = plt.pie(
            results['vote_count'],
            labels=results['candidate_name'],
            autopct='%1.1f%%',
            colors=colors,
            startangle=90
        )
        
        # Enhance text
        for text in texts:
            text.set_fontsize(11)
            text.set_fontweight('bold')
        
        for autotext in autotexts:
            autotext.set_color('white')
            autotext.set_fontweight('bold')
            autotext.set_fontsize(10)
        
        plt.title(f"Vote Distribution: {election['title']}", 
                 fontsize=16, fontweight='bold', pad=20)
        
        if save:
            filename = f"{self.output_dir}/election_{election_id}_distribution.png"
            plt.savefig(filename, dpi=300, bbox_inches='tight')
            print(f"✓ Chart saved: {filename}")
        
        plt.show()
    
    def plot_turnout_analysis(self, election_id, save=True):
        """
        Create visualization for voter turnout
        
        Args:
            election_id (int): Election ID
            save (bool): Whether to save the plot
        """
        turnout = self.get_voter_turnout(election_id)
        election = self.get_elections_data()
        election = election[election['id'] == election_id].iloc[0]
        
        fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(14, 6))
        
        # Turnout percentage gauge
        categories = ['Voted', 'Did Not Vote']
        values = [turnout['votes_cast'], 
                 turnout['total_voters'] - turnout['votes_cast']]
        colors = ['#2ecc71', '#e74c3c']
        
        ax1.pie(values, labels=categories, autopct='%1.1f%%', 
               colors=colors, startangle=90)
        ax1.set_title('Voter Turnout', fontsize=14, fontweight='bold')
        
        # Bar chart comparison
        ax2.bar(categories, values, color=colors)
        ax2.set_ylabel('Number of Voters', fontsize=12)
        ax2.set_title('Voting Statistics', fontsize=14, fontweight='bold')
        
        # Add value labels
        for i, v in enumerate(values):
            ax2.text(i, v, str(v), ha='center', va='bottom', fontweight='bold')
        
        fig.suptitle(f"Turnout Analysis: {election['title']}", 
                    fontsize=16, fontweight='bold')
        plt.tight_layout()
        
        if save:
            filename = f"{self.output_dir}/election_{election_id}_turnout.png"
            plt.savefig(filename, dpi=300, bbox_inches='tight')
            print(f"✓ Chart saved: {filename}")
        
        plt.show()
    
    def generate_election_report(self, election_id):
        """
        Generate comprehensive text report for an election
        
        Args:
            election_id (int): Election ID
        """
        print("\n" + "="*60)
        print("VOTE-EASY ELECTION ANALYTICS REPORT")
        print("="*60)
        
        # Get election info
        election = self.get_elections_data()
        election = election[election['id'] == election_id].iloc[0]
        
        print(f"\nElection: {election['title']}")
        print(f"Start Date: {election['start_date']}")
        print(f"End Date: {election['end_date']}")
        print(f"Status: {'Active' if election['is_active'] else 'Inactive'}")
        
        # Results
        print("\n" + "-"*60)
        print("ELECTION RESULTS")
        print("-"*60)
        
        results = self.get_election_results(election_id)
        total_votes = results['vote_count'].sum()
        
        print(f"\nTotal Votes Cast: {total_votes}")
        print(f"\nCandidate Rankings:")
        for idx, row in results.iterrows():
            percentage = (row['vote_count'] / total_votes * 100) if total_votes > 0 else 0
            print(f"{idx + 1}. {row['candidate_name']} ({row['party']})")
            print(f"   Votes: {row['vote_count']} ({percentage:.2f}%)")
        
        # Turnout
        print("\n" + "-"*60)
        print("VOTER TURNOUT ANALYSIS")
        print("-"*60)
        
        turnout = self.get_voter_turnout(election_id)
        print(f"\nTotal Registered Voters: {turnout['total_voters']}")
        print(f"Votes Cast: {turnout['votes_cast']}")
        print(f"Turnout Percentage: {turnout['turnout_percentage']}%")
        
        print("\n" + "="*60 + "\n")
        
        # Save report to file
        filename = f"{self.output_dir}/election_{election_id}_report.txt"
        with open(filename, 'w') as f:
            f.write("="*60 + "\n")
            f.write("VOTE-EASY ELECTION ANALYTICS REPORT\n")
            f.write("="*60 + "\n\n")
            f.write(f"Election: {election['title']}\n")
            f.write(f"Start Date: {election['start_date']}\n")
            f.write(f"End Date: {election['end_date']}\n")
            f.write(f"Status: {'Active' if election['is_active'] else 'Inactive'}\n\n")
            f.write("-"*60 + "\n")
            f.write("ELECTION RESULTS\n")
            f.write("-"*60 + "\n\n")
            f.write(f"Total Votes Cast: {total_votes}\n\n")
            f.write("Candidate Rankings:\n")
            for idx, row in results.iterrows():
                percentage = (row['vote_count'] / total_votes * 100) if total_votes > 0 else 0
                f.write(f"{idx + 1}. {row['candidate_name']} ({row['party']})\n")
                f.write(f"   Votes: {row['vote_count']} ({percentage:.2f}%)\n")
            f.write("\n" + "-"*60 + "\n")
            f.write("VOTER TURNOUT ANALYSIS\n")
            f.write("-"*60 + "\n\n")
            f.write(f"Total Registered Voters: {turnout['total_voters']}\n")
            f.write(f"Votes Cast: {turnout['votes_cast']}\n")
            f.write(f"Turnout Percentage: {turnout['turnout_percentage']}%\n")
        
        print(f"✓ Report saved: {filename}")


def main():
    """
    Main function to demonstrate analytics capabilities
    """
    print("\n" + "="*60)
    print("VOTE-EASY ANALYTICS MODULE")
    print("="*60 + "\n")
    
    # Initialize analytics
    analytics = VoteEasyAnalytics()
    
    # Connect to database
    if not analytics.connect():
        return
    
    try:
        # Get all elections
        elections = analytics.get_elections_data()
        
        if len(elections) == 0:
            print("No elections found in the database")
            return
        
        print("Available Elections:")
        for idx, election in elections.iterrows():
            print(f"{election['id']}. {election['title']}")
        
        # Get user input for election ID
        election_id = int(input("\nEnter Election ID for analysis: "))
        
        # Generate analytics
        print("\nGenerating analytics...")
        
        # Generate text report
        analytics.generate_election_report(election_id)
        
        # Generate visualizations
        print("\nGenerating visualizations...")
        analytics.plot_election_results(election_id)
        analytics.plot_candidate_comparison(election_id)
        analytics.plot_turnout_analysis(election_id)
        
        print("\n✓ Analytics generation complete!")
        print(f"✓ All outputs saved in '{analytics.output_dir}/' directory")
        
    except Exception as e:
        print(f"\n✗ Error during analytics: {e}")
    
    finally:
        # Disconnect from database
        analytics.disconnect()


if __name__ == "__main__":
    main()
