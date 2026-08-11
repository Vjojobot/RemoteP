using System;
using RemotePC.Models;
using RemotePC.Services;
namespace RemotePC.Endpoints
{
    public static class AudioEndpoints
    {
        // Lista los nombres de los dispositivos de salida activos
        public static void MapAudioEndpoints(this IEndpointRouteBuilder app)
        {
            app.MapGet("/audio/devices", async (AudioService audioService) =>
            {
                var devices = await audioService.GetOutputDeviceNamesAsync();
                return Results.Ok(devices);
            });

            // El servidor espera un JSON como: { "level": 50 }
            app.MapPost("/audio/volume", async (VolumeRequest request, AudioService audioService) =>
            {
                await audioService.SetMasterVolumeAsync(request.Level);
                return Results.Ok(new { message = $"Volumen cambiado a {request.Level}%" });
            });

            // El servidor espera un JSON como: { "deviceName": "Auriculares (Realtek Audio)" }
            app.MapPost("/audio/device", async (DeviceRequest request, AudioService audioService) =>
            {
                bool success = await audioService.SetDefaultOutputDeviceAsync(request.DeviceName);

                if (success)
                    return Results.Ok(new { message = $"Dispositivo cambiado a {request.DeviceName}" });

                return Results.NotFound(new { message = "Dispositivo no encontrado" });
            });
        }
    }
}