import ProfileCard from "../components/ProfileCard";

export default function Home() {

  const profiles = [
    { id: 1, name: "Rahul", age: 27, profession: "Engineer", city: "Delhi" },
    { id: 2, name: "Amit", age: 29, profession: "Doctor", city: "Mumbai" },
    { id: 3, name: "Sneha", age: 25, profession: "Teacher", city: "Lucknow" }
  ];

  return (
    <div style={{ background: "#f5f5f5", minHeight: "100vh" }}>

      {/* Hero Section */}
      <div style={{ textAlign: "center", padding: "40px" }}>
        <h2>Find Your Perfect Match ❤️</h2>
      </div>

      {/* Profiles Grid */}
      <div style={{
        display: "grid",
        gridTemplateColumns: "repeat(3, 1fr)",
        gap: "20px",
        padding: "20px"
      }}>
        {profiles.map(p => (
          <ProfileCard key={p.id} profile={p} />
        ))}
      </div>

    </div>
  );
}