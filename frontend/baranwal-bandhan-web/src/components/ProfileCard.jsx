export default function ProfileCard({ profile }) {
  return (
    <div style={{
      background: "white",
      borderRadius: "10px",
      padding: "15px",
      boxShadow: "0 2px 8px rgba(0,0,0,0.1)"
    }}>
      <img
        src="https://via.placeholder.com/150"
        alt="profile"
        style={{ width: "100%", borderRadius: "10px" }}
      />

      <h3>{profile.name}</h3>
      <p>{profile.age} yrs, {profile.profession}</p>
      <p>{profile.city}</p>

      <button style={{
        marginTop: "10px",
        background: "#8B0000",
        color: "white",
        padding: "8px",
        border: "none",
        borderRadius: "5px",
        cursor: "pointer"
      }}>
        View Profile
      </button>
    </div>
  );
}