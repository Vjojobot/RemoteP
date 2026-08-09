using RemotePC.Services;
using RemotePC.Models;
using RemotePC.Services;
namespace RemotePC.Endpoints
{
    public static class MediaEndpoints
    {
        public static void MapMediaEndpoints(this IEndpointRouteBuilder app)
        {
            app.MapPost("/media/playpause", (MediaKeyService mediaService) => {
                mediaService.PlayPause();
                return Results.Ok(new { message = "Play/Pause ejecutado" });
            });

            app.MapPost("/media/next", (MediaKeyService mediaService) => {
                mediaService.NextTrack();
                return Results.Ok(new { message = "Siguiente pista" });
            });

            app.MapPost("/media/previous", (MediaKeyService mediaService) => {
                mediaService.PreviousTrack();
                return Results.Ok(new { message = "Pista anterior" });
            });
        }
    }
}
