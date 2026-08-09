using RemotePC.Services;
using RemotePC.Endpoints;
var builder = WebApplication.CreateBuilder(args);
builder.Services.AddSingleton<AudioService>();
builder.Services.AddSingleton<MediaKeyService>();

var app = builder.Build();
app.MapAudioEndpoints();
app.MapMediaEndpoints();
app.Run();


