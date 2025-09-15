import { Box, Button, TextField } from "@mui/material";
import { useState } from "react";
import { registerUser } from "../services/api";

const RegisterForm = () => {
    const [registerRequest, setRegisterRequest] = useState({
        username: '', password: '', email: '', lastName: '', firstName: ''
    });

    const handleSubmit = async (e) => {
        e.preventDefault();
        try {
            // Implement registration logic here, e.g., call an API to register the user
            console.log("Registering user:", registerRequest);
            const response = await registerUser(registerRequest);
            console.log(response.data);
        } catch (error) {
            console.error("Registration failed:", error);
        }
    }

    return (
        <Box component="form" onSubmit={handleSubmit} sx={{ mb: 4 }}>
            <TextField 
                fullWidth 
                required
                label="Email address" 
                type="text" 
                sx={ {mb:2} }
                value={registerRequest.email}
                onChange={(e) => setRegisterRequest({...registerRequest, email: e.target.value})}
            />

            <TextField
                fullWidth 
                required
                label="Username" 
                type="text" 
                sx={ {mb:2} }
                value={registerRequest.username}
                onChange={(e) => setRegisterRequest({...registerRequest, username: e.target.value})}
            />

            <TextField
                fullWidth 
                required
                label="Password" 
                type="password" 
                sx={ {mb:2} }
                value={registerRequest.password}
                onChange={(e) => setRegisterRequest({...registerRequest, password: e.target.value})}
            />

            <TextField
                fullWidth 
                required
                label="Last name" 
                type="text" 
                sx={ {mb:2} }
                value={registerRequest.lastName}
                onChange={(e) => setRegisterRequest({...registerRequest, lastName: e.target.value})}
            />

            <TextField
                fullWidth 
                required
                label="First name" 
                type="text" 
                sx={ {mb:2} }
                value={registerRequest.firstName}
                onChange={(e) => setRegisterRequest({...registerRequest, firstName: e.target.value})}
            />

            <Button type="submit" variant="contained" color="primary">Register</Button>
        </Box>
    )
}

export default RegisterForm;