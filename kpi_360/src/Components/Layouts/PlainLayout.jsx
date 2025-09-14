import { Outlet } from "react-router-dom";

function PlainLayout() {
  return (
    <div className="plain-layout">
      <Outlet />
    </div>
  );
}

export default PlainLayout;
