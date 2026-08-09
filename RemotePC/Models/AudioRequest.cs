using System;

namespace RemotePC.Models
{

    public class VolumeRequest
    {
        public double Level { get; set; } 
    }

 
    public class DeviceRequest
    {
        public required string DeviceName { get; set; }
    }
}
