package com.example.changeip.mixin;

import com.example.changeip.ChangeIpClient;
import com.example.changeip.ProxyEntry;
import io.netty.channel.Channel;
import io.netty.handler.proxy.Socks5ProxyHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.net.InetSocketAddress;

/** Adds a SOCKS5 handler to the channel used for remote server connections. */
@Mixin(targets = "net.minecraft.network.Connection$1")
public class ConnectionInitMixin {
    @Inject(method = "initChannel", at = @At("TAIL"))
    private void changeip$addProxy(Channel channel, CallbackInfo ci) {
        ProxyEntry p = ChangeIpClient.activeProxy();
        if (p == null) return;
        InetSocketAddress addr = new InetSocketAddress(p.host(), p.port());
        Socks5ProxyHandler handler = p.user() == null
                ? new Socks5ProxyHandler(addr)
                : new Socks5ProxyHandler(addr, p.user(), p.pass());
        channel.pipeline().addFirst("changeip_proxy", handler);
    }
}
