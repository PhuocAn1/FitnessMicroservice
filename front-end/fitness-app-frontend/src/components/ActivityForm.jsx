import { Box, Button, FormControl, InputLabel, MenuItem, Select, TextField } from "@mui/material";
import { useState } from "react";
import { addActivity } from "../services/api";



const ActivityForm = ({onActivityAdded}) => {
    const [activity, setActivity] = useState({
        type: "RUNNING", duration: '', caloriesBurned: '',
        additionalMetrics: {}
    })

    const handleSubmit = async (e) => {
        e.preventDefault();
        
        try {
            await addActivity(activity); // This function call the API to add the activity
            onActivityAdded(); // Notify parent component that a new activity has been added
            setActivity({type: "RUNNING", duration: '', caloriesBurned: ''}); // Reset form
        } catch (error) {
            console.error("Failed to add activity:", error);
        }
    }

    return (
        <Box component="form" onSubmit={handleSubmit} sx={{ mb: 4 }}>
            <FormControl fullWidth sx={ { mb:2 } }>
                <InputLabel id="activity-type-label">Activity Type</InputLabel>
                <Select 
                    value={activity.type}
                    onChange={(e) => setActivity({...activity, type: e.target.value})}
                >
                    <MenuItem value="RUNNING">Running</MenuItem>
                    <MenuItem value="CYCLING">Cycling</MenuItem>
                    <MenuItem value="SWIMMING">Swimming</MenuItem>
                    <MenuItem value="WEIGHT_TRAINING">Weight training</MenuItem>
                    <MenuItem value="YOGA">Yoga</MenuItem>
                    <MenuItem value="CARDIO">Cardio</MenuItem>
                    <MenuItem value="STRETCHING">Stretching</MenuItem>
                </Select>
            </FormControl>

            <TextField 
                fullWidth 
                label="Duration (minutes)" 
                type="number" 
                sx={ {mb:2} }
                value={activity.duration}
                onChange={(e) => setActivity({...activity, duration: e.target.value})}
            />

            <TextField 
                fullWidth 
                label="Calories burned" 
                type="number" 
                sx={ {mb:2} }
                value={activity.caloriesBurned}
                onChange={(e) => setActivity({...activity, caloriesBurned: e.target.value})}
            />

            <Button type="submit" variant="contained" color="primary"> Add activity </Button>
        </Box>
    )
}

export default ActivityForm