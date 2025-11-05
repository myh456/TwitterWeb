## Twitter Web

最近，twitter在登录的时候会报错Attestation denied，我查了一下，好像是因为检测到手机有root的缘故（~~我Magisk里都装了Shamiko了，不知道为什么还会被检测到~~），不过我发现在网页上是不会影响的，所以写了这个程序，会直接调用WebView打开twitter。

这只是个临时解决方案，后续可以等等第三方twitter（比如[piko](https://github.com/crimera/piko)）怎么解决这个问题。