using System.Collections.Generic;
using System.Linq;
using System.Threading.Tasks;
using AudioSwitcher.AudioApi;
using AudioSwitcher.AudioApi.CoreAudio;
namespace RemotePC.Services
{
    public class AudioService
    {
        private readonly CoreAudioController _controller = new CoreAudioController();


        public async Task<IEnumerable<string>> GetOutputDeviceNamesAsync()
        {
            var devices = await _controller.GetPlaybackDevicesAsync(DeviceState.Active);
            return devices.Select(d => d.FullName);
        }


        public async Task<bool> SetDefaultOutputDeviceAsync(string deviceName)
        {
            var devices = await _controller.GetPlaybackDevicesAsync(DeviceState.Active);
            var targetDevice = devices.FirstOrDefault(d =>
                d.FullName.Contains(deviceName, System.StringComparison.OrdinalIgnoreCase));

            if (targetDevice != null)
            {
                await targetDevice.SetAsDefaultAsync();
                return true;
            }

            return false;
        }


        public async Task SetMasterVolumeAsync(double volumeLevel)
        {
            var defaultDevice = await _controller.GetDefaultDeviceAsync(DeviceType.Playback, Role.Multimedia);
            if (defaultDevice != null)
            {
                // AudioSwitcher usa la propiedad 'Volume' directamente (de 0 a 100)
                defaultDevice.Volume = volumeLevel;
            }
        }
    }
}