using RemotePC.Services;
using RemotePC.Endpoints;
var builder = WebApplication.CreateBuilder(args);
builder.WebHost.UseUrls("http://0.0.0.0:5000");
builder.Services.AddSingleton<AudioService>();
builder.Services.AddSingleton<MediaKeyService>();
builder.Services.AddHostedService<UdpDiscoveryService>();
var app = builder.Build();
app.MapAudioEndpoints();
app.MapMediaEndpoints();
app.Run();


