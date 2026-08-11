using System.Net;
using System.Net.Sockets;
using System.Text;

namespace RemotePC.Services
{
    // Atiende las solicitudes de descubrimiento del cliente Android por UDP broadcast
    public class UdpDiscoveryService : BackgroundService
    {
        private const int DiscoveryPort = 8888;
        private const string RequestMessage = "DISCOVER_REMOTEPC";
        private const string ResponseMessage = "DISCOVER_REMOTEPC_RESPONSE";
        private readonly ILogger<UdpDiscoveryService> _logger;

        public UdpDiscoveryService(ILogger<UdpDiscoveryService> logger)
        {
            _logger = logger;
        }

        protected override async Task ExecuteAsync(CancellationToken stoppingToken)
        {
            using var socket = new Socket(AddressFamily.InterNetwork, SocketType.Dgram, ProtocolType.Udp);
            socket.SetSocketOption(SocketOptionLevel.Socket, SocketOptionName.ReuseAddress, true);
            socket.Bind(new IPEndPoint(IPAddress.Any, DiscoveryPort));

            var buffer = new byte[1024];
            while (!stoppingToken.IsCancellationRequested)
            {
                try
                {
                    var remoteEndPoint = new IPEndPoint(IPAddress.Any, 0);
                    var result = await socket.ReceiveFromAsync(buffer, SocketFlags.None, remoteEndPoint, stoppingToken);
                    var message = Encoding.UTF8.GetString(buffer, 0, result.ReceivedBytes).Trim();

                    if (message.Equals(RequestMessage, StringComparison.OrdinalIgnoreCase))
                    {
                        _logger.LogInformation("Solicitud de descubrimiento recibida de {Remote}", result.RemoteEndPoint);
                        var response = Encoding.UTF8.GetBytes(ResponseMessage);
                        await socket.SendToAsync(response, SocketFlags.None, result.RemoteEndPoint, stoppingToken);
                    }
                }
                catch (OperationCanceledException) when (stoppingToken.IsCancellationRequested)
                {
                    break;
                }
                catch (SocketException ex)
                {
                    _logger.LogWarning(ex, "Error en el socket de descubrimiento");
                }
            }
        }
    }
}