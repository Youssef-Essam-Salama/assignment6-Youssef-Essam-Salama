inherit update-rc.d module-base

# See https://git.yoctoproject.org/poky/tree/meta/files/common-licenses
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

# TODO: Set this  with the path to your assignments rep.  Use ssh protocol and see lecture notes
# about how to setup ssh-agent for passwordless access
SRC_URI = "git://git@github.com/Youssef-Essam-Salama/assignment-7-Youssef-Essam-Salama.git;protocol=ssh;branch=master \
           file://ldd-start-stop \
           file://module_load \
           file://module_unload \
           file://scull_load \
           file://scull_unload \
           "

PV = "1.0+git${SRCPV}"
# TODO: set to reference a specific commit hash in your assignment repo
SRCREV = "8e835db1ed9ec2973d323f5948c2b2199ba4054e"

# This sets your staging directory based on WORKDIR, where WORKDIR is defined at
# https://docs.yoctoproject.org/ref-manual/variables.html?highlight=workdir#term-WORKDIR
# We reference the "server" directory here to build from the "server" directory
# in your assignments repo
S = "${WORKDIR}/git/misc-modules"
S_scull = "${WORKDIR}/git/scull"

# TODO: Add the aesdsocket application and any other files you need to install
# See https://git.yoctoproject.org/poky/plain/meta/conf/bitbake.conf?h=kirkstone

DEPENDS += "virtual/kernel"
do_compile[depends] += "virtual/kernel:do_shared_workdir make-mod-scripts:do_compile"

INITSCRIPT_PACKAGES = "${PN}"
INITSCRIPT_NAME:${PN} = "ldd-start-stop"
INITSCRIPT_PARAMS:${PN} = "defaults 98"

FILES:${PN} += "${sysconfdir}/init.d/ldd-start-stop \
                ${bindir}/scull_load \
                ${bindir}/scull_unload \
                ${bindir}/module_load \
                ${bindir}/module_unload \
                ${nonarch_base_libdir}/modules/${KERNEL_VERSION}/extra/scull.ko \
                ${nonarch_base_libdir}/modules/${KERNEL_VERSION}/extra/faulty.ko \
                ${nonarch_base_libdir}/modules/${KERNEL_VERSION}/extra/hello.ko"


do_configure () {
	:
}

do_compile () {
	unset CFLAGS CPPFLAGS CXXFLAGS LDFLAGS
	oe_runmake -C ${S} \
		KERNELDIR=${STAGING_KERNEL_DIR} \
		KERNELOUT=${STAGING_KERNEL_BUILDDIR} \
		CC="${KERNEL_CC}" LD="${KERNEL_LD}" AR="${KERNEL_AR}" \
		KCFLAGS="-std=gnu11 -Wno-declaration-after-statement" \
		modules
	oe_runmake -C ${S_scull} \
		KERNELDIR=${STAGING_KERNEL_DIR} \
		KERNELOUT=${STAGING_KERNEL_BUILDDIR} \
		CC="${KERNEL_CC}" LD="${KERNEL_LD}" AR="${KERNEL_AR}" \
		KCFLAGS="-std=gnu11 -Wno-declaration-after-statement" \
		modules
}

do_install () {
	# TODO: Install your binaries/scripts here.
	# Be sure to install the target directory with install -d first
	# Yocto variables ${D} and ${S} are useful here, which you can read about at 
	# https://docs.yoctoproject.org/ref-manual/variables.html?highlight=workdir#term-D
	# and
	# https://docs.yoctoproject.org/ref-manual/variables.html?highlight=workdir#term-S
	# See example at https://github.com/cu-ecen-aeld/ecen5013-yocto/blob/ecen5013-hello-world/meta-ecen5013/recipes-ecen5013/ecen5013-hello-world/ecen5013-hello-world_git.bb

	install -d ${D}${sysconfdir}/init.d
	install -m 0755 ${WORKDIR}/ldd-start-stop ${D}${sysconfdir}/init.d/

	install -d ${D}${bindir}
	install -m 0755 ${WORKDIR}/scull_load ${D}${bindir}/
	install -m 0755 ${WORKDIR}/scull_unload ${D}${bindir}/
	install -m 0755 ${WORKDIR}/module_load ${D}${bindir}/
	install -m 0755 ${WORKDIR}/module_unload ${D}${bindir}/

	install -d ${D}${nonarch_base_libdir}/modules/${KERNEL_VERSION}/extra
	install -m 0644 ${S_scull}/scull.ko ${D}${nonarch_base_libdir}/modules/${KERNEL_VERSION}/extra/
	install -m 0644 ${S}/faulty.ko ${D}${nonarch_base_libdir}/modules/${KERNEL_VERSION}/extra/
	install -m 0644 ${S}/hello.ko ${D}${nonarch_base_libdir}/modules/${KERNEL_VERSION}/extra/
}
