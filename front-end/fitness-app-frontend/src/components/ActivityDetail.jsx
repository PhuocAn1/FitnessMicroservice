import { useEffect, useState } from "react"
import { useParams } from "react-router"
import { getActivityById, getActivityDetails } from "../services/api";
import { Box, Card, CardContent, Divider, Typography } from "@mui/material";

const ActivityDetail = () => {
    const {id} = useParams();
    const [activity, setActivity] = useState(null);
    const [recommendation, setRecommendation] = useState(null);

    const fecthActivityDetail = async () => {
        try {

            // const response = await getActivityDetails(id);
            // console.log("Activities detail fetched:", response.data);
            // setActivity(response.data.data);
            // setRecommendation(response.data.data.recommendation);

            const activityResponse = await getActivityById(id);
            console.log("Activity fetched:", activityResponse.data);
            setActivity(activityResponse.data.data);

            const recommendationResponse = await getActivityDetails(id);
            console.log("Recommendation fetched:", recommendationResponse.data.data);
            setRecommendation(recommendationResponse.data.data);

        } catch (error) {
            console.error("Failed to fetch activities detail:", error);
        }
    }

    useEffect(() => {
        fecthActivityDetail();
    }, [id]);

    if (!activity) {
        return <Typography>Loading...</Typography>;
    }

    return (
         <Box sx={{ maxWidth: 800, mx: 'auto', p: 2 }}>
            <Card sx={{ mb: 2 }}>
                <CardContent>
                    <Typography variant="h5" gutterBottom>Activity Details</Typography>
                    <Typography>Type: {activity.type}</Typography>
                    <Typography>Duration: {activity.duration} minutes</Typography>
                    <Typography>Calories Burned: {activity.caloriesBurned}</Typography>
                    <Typography>Date: {new Date(activity.createdAt).toLocaleString()}</Typography>
                </CardContent>
            </Card>

            {recommendation && (
                <Card>
                    <CardContent>
                        <Typography variant="h5" gutterBottom>AI Recommendation</Typography>
                        <Typography variant="h6">Analysis</Typography>
                        <Typography paragraph>{recommendation.recommendation}</Typography>
                        
                        <Divider sx={{ my: 2 }} />
                        
                        <Typography variant="h6">Improvements</Typography>
                        {recommendation?.improvements?.map((improvement, index) => (
                            <Typography key={index} paragraph>• {recommendation.improvements}</Typography>
                        ))}
                        
                        <Divider sx={{ my: 2 }} />
                        
                        <Typography variant="h6">Suggestions</Typography>
                        {recommendation?.suggestions?.map((suggestion, index) => (
                            <Typography key={index} paragraph>• {suggestion}</Typography>
                        ))}
                        
                        <Divider sx={{ my: 2 }} />
                        
                        <Typography variant="h6">Safety Guidelines</Typography>
                        {recommendation?.safety?.map((safety, index) => (
                            <Typography key={index} paragraph>• {safety}</Typography>
                        ))}
                    </CardContent>
                </Card>
            )}
        </Box>
    )
}

export default ActivityDetail