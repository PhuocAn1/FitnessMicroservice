import { Box, Button, Typography } from "@mui/material";
import { useContext, useEffect, useState } from "react";
import { AuthContext } from "react-oauth2-code-pkce";
import { useDispatch } from "react-redux";
import { BrowserRouter as Router, Navigate, Route, Routes, useLocation, useNavigate } from "react-router";
import { setCredentials } from "./store/authSlice";
import ActivityForm from "./components/ActivityForm";
import ActivityList from "./components/ActivityList";
import ActivityDetail from "./components/ActivityDetail";
import RegisterForm from "./components/RegisterForm";

const ActvitiesPage = () => {
  return (<Box sx={{ p: 2, border: '1px dashed grey' }}>
    <ActivityForm onActivityAdded = {() => window.location.reload()} />
    <ActivityList />
  </Box>);
}

function App() {
  const { token, tokenData, logIn, logOut, isAuthenticated } = useContext(AuthContext);
  const dispatch = useDispatch();
  const [authReady, setAuthReady] = useState(false);
  const navigate = useNavigate();

  useEffect(() => {
    if (token) {
      dispatch(setCredentials({token, user: tokenData}));
      setAuthReady(true);
    }
  }, [token, tokenData, dispatch]);

  return (
    <>
      <Routes>
        <Route
          path="/"
          element={
            token ? (
              <Navigate to="/activities" replace />
            ) : (
              <Box sx={{ height: "100vh", display: "flex", flexDirection: "column", alignItems: "center", justifyContent: "center", textAlign: "center" }}>
                <Typography variant="h4" gutterBottom>
                  Welcome to the Fitness Tracker App
                </Typography>
                <Typography variant="subtitle1" sx={{ mb: 3 }}>
                  Please login to access your activities
                </Typography>
                <Button variant="contained" color="primary" size="large" onClick={() => logIn()}>
                  LOGIN
                </Button>
                <Typography variant="subtitle1" sx={{ mb: 3 }}>
                  Register if you don't have an account yet.
                </Typography>
                <Button variant="contained" color="primary" size="large" onClick={() => navigate('/register')}>
                  REGISTER
                </Button>
              </Box>
            )
          }
        />

        <Route path="/register" element={<RegisterForm />} />
        <Route path="/activities" element={token ? <ActvitiesPage /> : <Navigate to="/" replace />} />
        <Route path="/activities/:id" element={token ? <ActivityDetail /> : <Navigate to="/" replace />} />
      </Routes>

      {token && (
        <Box sx={{ p: 2, border: '1px dashed grey' }}>
          <Button variant="contained" color="secondary" onClick={logOut}>
            Logout
          </Button>
        </Box>
      )}
    </>
  )
}

export default App;