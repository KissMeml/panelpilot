import 'dart:math' as math;
import 'dart:ui';

import 'package:material_ui/material_ui.dart';

class MiuixColors {
  static const blue = Color(0xFF2F7BF6);
  static const blueDeep = Color(0xFF1D5FE0);
  static const blueLight = Color(0xFF6BA6FF);
  static const blueSoft = Color(0xFFEAF2FF);
  static const background = Color(0xFFF4F8FF);
  static const line = Color(0xFFDCE7FB);
  static const ink = Color(0xFF101C33);
  static const inkSoft = Color(0xFF5E6E8C);
  static const mint = Color(0xFF23B6A3);
  static const amber = Color(0xFFF2A33A);
  static const danger = Color(0xFFEF5B6B);
}

// Miuix result icon badge
class MiuixIconBadge extends StatelessWidget {
  final IconData icon;
  final double size;
  final bool gradient;
  final Color? color;

  const MiuixIconBadge({
    super.key,
    required this.icon,
    this.size = 44,
    this.gradient = false,
    this.color,
  });

  @override
  Widget build(BuildContext context) {
    return Container(
      width: size,
      height: size,
      decoration: BoxDecoration(
        borderRadius: BorderRadius.circular(size * 0.32),
        gradient: gradient
            ? const LinearGradient(
                begin: Alignment.topLeft,
                end: Alignment.bottomRight,
                colors: [Color(0xFF5A9BFF), MiuixColors.blue],
              )
            : null,
        color: gradient ? null : (color ?? MiuixColors.blueSoft),
        boxShadow: gradient
            ? const [
                BoxShadow(
                  color: Color(0x332F7BF6),
                  blurRadius: 14,
                  offset: Offset(0, 6),
                ),
              ]
            : null,
      ),
      child: Icon(
        icon,
        size: size * 0.52,
        color: gradient ? Colors.white : MiuixColors.blue,
      ),
    );
  }
}

/// Frosted glass surface used for hero panels, nav bars and floating headers.
class MiuixGlass extends StatelessWidget {
  final Widget child;
  final BorderRadiusGeometry? borderRadius;
  final EdgeInsetsGeometry? padding;
  final double blur;
  final Gradient? gradient;
  final Color? tint;
  final BoxShape shape;

  const MiuixGlass({
    super.key,
    required this.child,
    this.borderRadius,
    this.padding,
    this.blur = 24,
    this.gradient,
    this.tint,
    this.shape = BoxShape.rectangle,
  });

  @override
  Widget build(BuildContext context) {
    final radius = shape == BoxShape.circle
        ? null
        : (borderRadius ?? BorderRadius.circular(28));
    final surface = BoxDecoration(
      shape: shape,
      borderRadius: radius,
      gradient: gradient ??
          LinearGradient(
            begin: Alignment.topLeft,
            end: Alignment.bottomRight,
            colors: [
              Colors.white.withValues(alpha: 0.86),
              (tint ?? const Color(0xFFEDF5FF)).withValues(alpha: 0.62),
            ],
          ),
      border: Border.all(
        color: Colors.white.withValues(alpha: 0.92),
        width: 1.2,
      ),
      boxShadow: [
        BoxShadow(
          color: MiuixColors.blue.withValues(alpha: 0.13),
          blurRadius: 30,
          offset: const Offset(0, 12),
        ),
      ],
    );
    // Backdrop blur must wrap the translucent surface, while the outer shadow
    // stays outside the clip so it isn't cut off.
    final BoxDecoration shadowDecoration = BoxDecoration(
      borderRadius: radius,
      boxShadow: surface.boxShadow,
    );
    final blurred = ClipRRect(
      borderRadius: radius ?? BorderRadius.circular(0),
      child: BackdropFilter(
        filter: ImageFilter.blur(sigmaX: blur, sigmaY: blur),
        child: Container(
          padding: padding,
          decoration: BoxDecoration(
            shape: shape,
            borderRadius: radius,
            gradient: surface.gradient,
            border: surface.border,
          ),
          child: child,
        ),
      ),
    );
    if (shape == BoxShape.circle) {
      return Container(
        decoration: BoxDecoration(
          shape: BoxShape.circle,
          boxShadow: surface.boxShadow,
        ),
        child: ClipOval(child: blurred),
      );
    }
    return Container(decoration: shadowDecoration, child: blurred);
  }
}

class MiuixCard extends StatelessWidget {
  final Widget child;
  final EdgeInsetsGeometry padding;
  final VoidCallback? onTap;
  final bool glass;
  final double radius;
  final Color? color;
  final Gradient? gradient;

  const MiuixCard({
    super.key,
    required this.child,
    this.padding = const EdgeInsets.all(16),
    this.onTap,
    this.glass = false,
    this.radius = 24,
    this.color,
    this.gradient,
  });

  @override
  Widget build(BuildContext context) {
    if (glass) {
      return MiuixGlass(
        borderRadius: BorderRadius.circular(radius),
        padding: padding,
        child: onTap == null ? child : _tapWrapper(child),
      );
    }
    final content = Container(
      decoration: BoxDecoration(
        borderRadius: BorderRadius.circular(radius),
        color: gradient == null ? (color ?? Colors.white.withValues(alpha: 0.9)) : null,
        gradient: gradient,
        border: Border.all(
          color: Colors.white.withValues(alpha: 0.95),
          width: 1,
        ),
        boxShadow: [
          BoxShadow(
            color: MiuixColors.blue.withValues(alpha: 0.075),
            blurRadius: 24,
            offset: const Offset(0, 10),
          ),
        ],
      ),
      child: _tapWrapper(child),
    );
    return content;
  }

  Widget _tapWrapper(Widget child) {
    if (onTap == null) {
      return Padding(padding: padding, child: child);
    }
    return Material(
      color: Colors.transparent,
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(radius),
        splashColor: MiuixColors.blue.withValues(alpha: 0.06),
        highlightColor: Colors.transparent,
        child: Padding(padding: padding, child: child),
      ),
    );
  }
}

/// Soft blue-white gradient background with liquid light blobs.
class MiuixBackground extends StatelessWidget {
  final Widget child;

  const MiuixBackground({super.key, required this.child});

  Widget _blob(double size, Color color) {
    return IgnorePointer(
      child: Container(
        width: size,
        height: size,
        decoration: BoxDecoration(
          shape: BoxShape.circle,
          gradient: RadialGradient(
            colors: [color, color.withValues(alpha: 0)],
          ),
        ),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return Stack(
      fit: StackFit.expand,
      children: [
        const DecoratedBox(
          decoration: BoxDecoration(
            gradient: LinearGradient(
              begin: Alignment.topLeft,
              end: Alignment.bottomRight,
              colors: [
                Color(0xFFF9FBFF),
                Color(0xFFEDF4FF),
                Color(0xFFF6FAFF),
              ],
              stops: [0.0, 0.55, 1.0],
            ),
          ),
        ),
        Positioned(
          top: -130,
          right: -90,
          child: _blob(340, MiuixColors.blue.withValues(alpha: 0.24)),
        ),
        Positioned(
          top: 240,
          left: -130,
          child: _blob(300, const Color(0xFF62B6FF).withValues(alpha: 0.2)),
        ),
        Positioned(
          bottom: 60,
          right: -100,
          child: _blob(320, const Color(0xFF7C9BFF).withValues(alpha: 0.16)),
        ),
        Positioned(
          bottom: -140,
          left: 40,
          child: _blob(280, const Color(0xFFB7DCFF).withValues(alpha: 0.28)),
        ),
        child,
      ],
    );
  }
}

/// MIUI X styled rotating gradient ring used as the app-wide loading indicator.
class MiuixSpinner extends StatefulWidget {
  final double size;
  final Color? color;
  final double strokeWidth;

  const MiuixSpinner({
    super.key,
    this.size = 32,
    this.color,
    this.strokeWidth = 3.2,
  });

  @override
  State<MiuixSpinner> createState() => _MiuixSpinnerState();
}

class _MiuixSpinnerState extends State<MiuixSpinner>
    with SingleTickerProviderStateMixin {
  late final AnimationController _controller;

  @override
  void initState() {
    super.initState();
    _controller = AnimationController(
      vsync: this,
      duration: const Duration(milliseconds: 1150),
    )..repeat();
  }

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      width: widget.size,
      height: widget.size,
      child: AnimatedBuilder(
        animation: _controller,
        builder: (context, _) {
          return CustomPaint(
            painter: _SpinnerPainter(
              progress: _controller.value,
              color: widget.color ?? MiuixColors.blue,
              strokeWidth: widget.strokeWidth *
                  (widget.size < 24 ? 0.6 : 1.0),
            ),
          );
        },
      ),
    );
  }
}

class _SpinnerPainter extends CustomPainter {
  final double progress;
  final Color color;
  final double strokeWidth;

  _SpinnerPainter({
    required this.progress,
    required this.color,
    required this.strokeWidth,
  });

  @override
  void paint(Canvas canvas, Size size) {
    final center = Offset(size.width / 2, size.height / 2);
    final radius = (size.shortestSide - strokeWidth) / 2;
    final rect = Rect.fromCircle(center: center, radius: radius);
    final start = progress * math.pi * 2;

    // Soft track
    final trackPaint = Paint()
      ..style = PaintingStyle.stroke
      ..strokeWidth = strokeWidth
      ..color = color.withValues(alpha: 0.12);
    canvas.drawCircle(center, radius, trackPaint);

    // Glowing gradient arc
    final glowPaint = Paint()
      ..style = PaintingStyle.stroke
      ..strokeWidth = strokeWidth + 8
      ..strokeCap = StrokeCap.round
      ..color = color.withValues(alpha: 0.14)
      ..maskFilter = const MaskFilter.blur(BlurStyle.normal, 4);
    canvas.drawArc(rect, start, math.pi * 1.35, false, glowPaint);

    final arcPaint = Paint()
      ..style = PaintingStyle.stroke
      ..strokeWidth = strokeWidth
      ..strokeCap = StrokeCap.round
      ..shader = SweepGradient(
        colors: [
          color.withValues(alpha: 0.05),
          MiuixColors.blueLight,
          color,
        ],
        stops: const [0.0, 0.55, 1.0],
        transform: GradientRotation(start),
      ).createShader(rect);
    canvas.drawArc(rect, start, math.pi * 1.35, false, arcPaint);
  }

  @override
  bool shouldRepaint(_SpinnerPainter oldDelegate) =>
      oldDelegate.progress != progress ||
      oldDelegate.color != color ||
      oldDelegate.strokeWidth != strokeWidth;
}

class MiuixLoadingView extends StatelessWidget {
  final String label;

  const MiuixLoadingView({super.key, this.label = '加载中…'});

  @override
  Widget build(BuildContext context) {
    return Center(
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          const MiuixSpinner(size: 38),
          const SizedBox(height: 14),
          Text(
            label,
            style: const TextStyle(
              color: MiuixColors.inkSoft,
              fontSize: 13,
              fontWeight: FontWeight.w500,
            ),
          ),
        ],
      ),
    );
  }
}

class MiuixNavItem {
  final IconData icon;
  final IconData selectedIcon;
  final String label;

  const MiuixNavItem({
    required this.icon,
    required this.selectedIcon,
    required this.label,
  });
}

/// KSU-style liquid glass capsule bottom navigation bar.
class MiuixBottomNav extends StatelessWidget {
  final int selectedIndex;
  final ValueChanged<int> onSelected;
  final List<MiuixNavItem> items;

  const MiuixBottomNav({
    super.key,
    required this.selectedIndex,
    required this.onSelected,
    required this.items,
  });

  @override
  Widget build(BuildContext context) {
    return Container(
      height: 68,
      decoration: BoxDecoration(
        borderRadius: BorderRadius.circular(34),
        boxShadow: [
          BoxShadow(
            color: MiuixColors.blue.withValues(alpha: 0.18),
            blurRadius: 30,
            offset: const Offset(0, 12),
          ),
        ],
      ),
      child: ClipRRect(
        borderRadius: BorderRadius.circular(34),
        child: BackdropFilter(
          filter: ImageFilter.blur(sigmaX: 26, sigmaY: 26),
          child: Container(
            decoration: BoxDecoration(
              borderRadius: BorderRadius.circular(34),
              gradient: LinearGradient(
                begin: Alignment.topLeft,
                end: Alignment.bottomRight,
                colors: [
                  Colors.white.withValues(alpha: 0.84),
                  Colors.white.withValues(alpha: 0.55),
                  const Color(0xFFE8F2FF).withValues(alpha: 0.68),
                ],
              ),
              border: Border.all(
                color: Colors.white.withValues(alpha: 0.95),
                width: 1.3,
              ),
            ),
            child: TweenAnimationBuilder<double>(
              tween: Tween(end: selectedIndex.toDouble()),
              duration: const Duration(milliseconds: 280),
              curve: Curves.easeOutCubic,
              builder: (context, value, _) {
                return LayoutBuilder(
                  builder: (context, constraints) {
                    final width = constraints.maxWidth;
                    final itemWidth = width / items.length;
                    final pillWidth = itemWidth - 12;
                    return Stack(
                      children: [
                        Positioned(
                          left: value * itemWidth + 6,
                          top: 11,
                          width: pillWidth,
                          height: 46,
                          child: Container(
                            decoration: BoxDecoration(
                              borderRadius: BorderRadius.circular(23),
                              gradient: const LinearGradient(
                                begin: Alignment.topLeft,
                                end: Alignment.bottomRight,
                                colors: [
                                  Color(0xFF5A9BFF),
                                  MiuixColors.blue,
                                  MiuixColors.blueDeep,
                                ],
                              ),
                              boxShadow: [
                                BoxShadow(
                                  color:
                                      MiuixColors.blue.withValues(alpha: 0.38),
                                  blurRadius: 16,
                                  offset: const Offset(0, 6),
                                ),
                              ],
                            ),
                          ),
                        ),
                        Row(
                          children: [
                            for (var i = 0; i < items.length; i++)
                              Expanded(
                                child: _NavButton(
                                  item: items[i],
                                  selected: i == selectedIndex,
                                  onTap: () => onSelected(i),
                                ),
                              ),
                          ],
                        ),
                      ],
                    );
                  },
                );
              },
            ),
          ),
        ),
      ),
    );
  }
}

class _NavButton extends StatelessWidget {
  final MiuixNavItem item;
  final bool selected;
  final VoidCallback onTap;

  const _NavButton({
    required this.item,
    required this.selected,
    required this.onTap,
  });

  @override
  Widget build(BuildContext context) {
    final color = selected ? Colors.white : MiuixColors.inkSoft;
    return GestureDetector(
      behavior: HitTestBehavior.opaque,
      onTap: onTap,
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          AnimatedScale(
            scale: selected ? 1.08 : 1.0,
            duration: const Duration(milliseconds: 220),
            curve: Curves.easeOutBack,
            child: Icon(
              selected ? item.selectedIcon : item.icon,
              size: 23,
              color: color,
            ),
          ),
          const SizedBox(height: 3),
          Text(
            item.label,
            style: TextStyle(
              color: color,
              fontSize: 11,
              fontWeight: selected ? FontWeight.w700 : FontWeight.w500,
              letterSpacing: 0.2,
            ),
          ),
        ],
      ),
    );
  }
}

/// Floating circular glass action button used in transparent app bars.
class MiuixGlassButton extends StatelessWidget {
  final IconData icon;
  final VoidCallback? onPressed;
  final String? tooltip;
  final Color? iconColor;

  const MiuixGlassButton({
    super.key,
    required this.icon,
    this.onPressed,
    this.tooltip,
    this.iconColor,
  });

  @override
  Widget build(BuildContext context) {
    final button = MiuixGlass(
      shape: BoxShape.circle,
      padding: EdgeInsets.zero,
      blur: 18,
      child: SizedBox(
        width: 42,
        height: 42,
        child: IconButton(
          padding: EdgeInsets.zero,
          iconSize: 20,
          constraints: const BoxConstraints.tightFor(width: 42, height: 42),
          style: IconButton.styleFrom(
            tapTargetSize: MaterialTapTargetSize.shrinkWrap,
            minimumSize: const Size(42, 42),
            padding: EdgeInsets.zero,
          ),
          onPressed: onPressed,
          icon: Icon(icon, color: iconColor ?? MiuixColors.ink),
        ),
      ),
    );
    if (tooltip == null) return button;
    return Tooltip(message: tooltip!, child: button);
  }
}

const kMiuixInputBorder = OutlineInputBorder(
  borderRadius: BorderRadius.all(Radius.circular(18)),
  borderSide: BorderSide(color: MiuixColors.line, width: 1.2),
);

const kMiuixInputBorderFocused = OutlineInputBorder(
  borderRadius: BorderRadius.all(Radius.circular(18)),
  borderSide: BorderSide(color: MiuixColors.blue, width: 1.6),
);

class MiuixTheme {
  static ThemeData light() {
    final scheme = ColorScheme.fromSeed(
      seedColor: MiuixColors.blue,
      brightness: Brightness.light,
    ).copyWith(
      primary: MiuixColors.blue,
      onPrimary: Colors.white,
      primaryContainer: MiuixColors.blueSoft,
      onPrimaryContainer: MiuixColors.blueDeep,
      secondary: MiuixColors.blueLight,
      surface: Colors.white,
      onSurface: MiuixColors.ink,
      onSurfaceVariant: MiuixColors.inkSoft,
      outline: MiuixColors.line,
      outlineVariant: MiuixColors.line,
      error: MiuixColors.danger,
    );
    final base = ThemeData(
      colorScheme: scheme,
      useMaterial3: true,
      fontFamily: 'Roboto',
      splashFactory: InkSparkle.splashFactory,
    );
    final baseText = base.textTheme.apply(
      bodyColor: MiuixColors.ink,
      displayColor: MiuixColors.ink,
    );
    return base.copyWith(
      scaffoldBackgroundColor: Colors.transparent,
      appBarTheme: const AppBarTheme(
        backgroundColor: Colors.transparent,
        surfaceTintColor: Colors.transparent,
        elevation: 0,
        scrolledUnderElevation: 0,
        centerTitle: false,
        iconTheme: IconThemeData(color: MiuixColors.ink),
        actionsIconTheme: IconThemeData(color: MiuixColors.ink),
        titleTextStyle: TextStyle(
          fontFamily: 'Roboto',
          color: MiuixColors.ink,
          fontSize: 22,
          fontWeight: FontWeight.w800,
          letterSpacing: 0.2,
        ),
      ),
      cardTheme: CardThemeData(
        color: Colors.white.withValues(alpha: 0.9),
        surfaceTintColor: Colors.transparent,
        elevation: 0,
        margin: EdgeInsets.zero,
        shadowColor: MiuixColors.blue.withValues(alpha: 0.12),
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(24),
          side: BorderSide(
            color: Colors.white.withValues(alpha: 0.95),
            width: 1,
          ),
        ),
      ),
      dividerTheme: DividerThemeData(
        color: MiuixColors.line.withValues(alpha: 0.7),
        thickness: 1,
        space: 1,
      ),
      inputDecorationTheme: InputDecorationTheme(
        filled: true,
        fillColor: Colors.white.withValues(alpha: 0.78),
        contentPadding: const EdgeInsets.symmetric(horizontal: 16, vertical: 14),
        hintStyle: TextStyle(
          fontFamily: 'Roboto',
          color: MiuixColors.inkSoft.withValues(alpha: 0.65),
          fontSize: 14,
        ),
        labelStyle: const TextStyle(
          fontFamily: 'Roboto',color: MiuixColors.inkSoft),
        prefixIconColor: MiuixColors.blue,
        suffixIconColor: MiuixColors.inkSoft,
        border: kMiuixInputBorder,
        enabledBorder: kMiuixInputBorder,
        focusedBorder: kMiuixInputBorderFocused,
        errorBorder: const OutlineInputBorder(
          borderRadius: BorderRadius.all(Radius.circular(18)),
          borderSide: BorderSide(color: MiuixColors.danger, width: 1.2),
        ),
        focusedErrorBorder: const OutlineInputBorder(
          borderRadius: BorderRadius.all(Radius.circular(18)),
          borderSide: BorderSide(color: MiuixColors.danger, width: 1.5),
        ),
      ),
      filledButtonTheme: FilledButtonThemeData(
        style: FilledButton.styleFrom(
          backgroundColor: MiuixColors.blue,
          foregroundColor: Colors.white,
          elevation: 0,
          minimumSize: const Size(64, 46),
          padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 12),
          shape: const StadiumBorder(),
          textStyle: const TextStyle(
          fontFamily: 'Roboto',fontWeight: FontWeight.w700, fontSize: 14),
        ),
      ),
      outlinedButtonTheme: OutlinedButtonThemeData(
        style: OutlinedButton.styleFrom(
          foregroundColor: MiuixColors.blueDeep,
          backgroundColor: Colors.white.withValues(alpha: 0.72),
          side: const BorderSide(color: MiuixColors.line, width: 1.1),
          minimumSize: const Size(56, 42),
          padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 10),
          shape: const StadiumBorder(),
          textStyle: const TextStyle(
          fontFamily: 'Roboto',fontWeight: FontWeight.w600, fontSize: 13),
        ),
      ),
      textButtonTheme: TextButtonThemeData(
        style: TextButton.styleFrom(
          foregroundColor: MiuixColors.blue,
          shape: const StadiumBorder(),
          textStyle: const TextStyle(
          fontFamily: 'Roboto',fontWeight: FontWeight.w600),
        ),
      ),
      chipTheme: ChipThemeData(
        backgroundColor: Colors.white.withValues(alpha: 0.78),
        selectedColor: MiuixColors.blueSoft,
        side: const BorderSide(color: MiuixColors.line),
        shape: const StadiumBorder(),
        labelStyle: const TextStyle(
          fontFamily: 'Roboto',
          color: MiuixColors.ink,
          fontSize: 12.5,
          fontWeight: FontWeight.w500,
        ),
        checkmarkColor: MiuixColors.blue,
        padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 4),
      ),
      switchTheme: SwitchThemeData(
        thumbColor: WidgetStateProperty.resolveWith((states) {
          return states.contains(WidgetState.selected)
              ? Colors.white
              : const Color(0xFFB7C7E2);
        }),
        trackColor: WidgetStateProperty.resolveWith((states) {
          return states.contains(WidgetState.selected)
              ? MiuixColors.blue
              : const Color(0xFFDCE7FB);
        }),
        trackOutlineColor: WidgetStateProperty.all(Colors.transparent),
      ),
      segmentedButtonTheme: SegmentedButtonThemeData(
        style: ButtonStyle(
          backgroundColor: WidgetStateProperty.resolveWith((states) {
            return states.contains(WidgetState.selected)
                ? MiuixColors.blue
                : Colors.white.withValues(alpha: 0.65);
          }),
          foregroundColor: WidgetStateProperty.resolveWith((states) {
            return states.contains(WidgetState.selected)
                ? Colors.white
                : MiuixColors.inkSoft;
          }),
          side: WidgetStateProperty.all(
            const BorderSide(color: MiuixColors.line),
          ),
          shape: WidgetStateProperty.all(
            RoundedRectangleBorder(borderRadius: BorderRadius.circular(16)),
          ),
          elevation: WidgetStateProperty.all(0),
          textStyle: WidgetStateProperty.all(
            const TextStyle(
          fontFamily: 'Roboto',fontSize: 13, fontWeight: FontWeight.w600),
          ),
        ),
      ),
      dialogTheme: DialogThemeData(
        backgroundColor: const Color(0xF8FFFFFF),
        surfaceTintColor: Colors.transparent,
        elevation: 0,
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(28),
          side: BorderSide(
            color: Colors.white.withValues(alpha: 0.9),
            width: 1.2,
          ),
        ),
        titleTextStyle: const TextStyle(
          fontFamily: 'Roboto',
          color: MiuixColors.ink,
          fontSize: 18,
          fontWeight: FontWeight.w800,
        ),
        contentTextStyle: const TextStyle(
          fontFamily: 'Roboto',
          color: MiuixColors.inkSoft,
          fontSize: 14,
          height: 1.45,
        ),
      ),
      snackBarTheme: SnackBarThemeData(
        backgroundColor: const Color(0xF0304266),
        contentTextStyle: const TextStyle(
          fontFamily: 'Roboto',
          color: Colors.white,
          fontWeight: FontWeight.w500,
        ),
        behavior: SnackBarBehavior.floating,
        elevation: 0,
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(18)),
      ),
      bottomSheetTheme: const BottomSheetThemeData(
        backgroundColor: Colors.white,
        surfaceTintColor: Colors.transparent,
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.vertical(top: Radius.circular(28)),
        ),
      ),
      progressIndicatorTheme: const ProgressIndicatorThemeData(
        color: MiuixColors.blue,
        linearTrackColor: Color(0xFFDCE7FB),
        circularTrackColor: Color(0xFFDCE7FB),
        refreshBackgroundColor: Colors.white,
      ),
      listTileTheme: const ListTileThemeData(
        iconColor: MiuixColors.blue,
        textColor: MiuixColors.ink,
        titleTextStyle: TextStyle(
          fontFamily: 'Roboto',
          color: MiuixColors.ink,
          fontWeight: FontWeight.w600,
          fontSize: 15,
        ),
        subtitleTextStyle: TextStyle(
          fontFamily: 'Roboto',
          color: MiuixColors.inkSoft,
          fontSize: 12.5,
        ),
      ),
      popupMenuTheme: PopupMenuThemeData(
        color: Colors.white,
        surfaceTintColor: Colors.transparent,
        elevation: 8,
        shadowColor: MiuixColors.blue.withValues(alpha: 0.18),
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(20),
          side: const BorderSide(color: MiuixColors.line),
        ),
        textStyle: const TextStyle(
          fontFamily: 'Roboto',
          color: MiuixColors.ink,
          fontWeight: FontWeight.w500,
          fontSize: 14,
        ),
      ),
      floatingActionButtonTheme: const FloatingActionButtonThemeData(
        backgroundColor: MiuixColors.blue,
        foregroundColor: Colors.white,
        elevation: 0,
        focusElevation: 0,
        hoverElevation: 0,
        highlightElevation: 0,
        shape: CircleBorder(side: BorderSide.none),
      ),
      textTheme: baseText.copyWith(
        titleLarge: baseText.titleLarge?.copyWith(
          color: MiuixColors.ink,
          fontWeight: FontWeight.w800,
          fontSize: 24,
          letterSpacing: -0.2,
        ),
        titleMedium: baseText.titleMedium?.copyWith(
          color: MiuixColors.ink,
          fontWeight: FontWeight.w700,
          fontSize: 17,
        ),
        titleSmall: baseText.titleSmall?.copyWith(
          color: MiuixColors.ink,
          fontWeight: FontWeight.w700,
          fontSize: 15,
        ),
        bodyMedium: baseText.bodyMedium?.copyWith(
          color: MiuixColors.ink,
          fontSize: 14,
        ),
        bodySmall: baseText.bodySmall?.copyWith(
          color: MiuixColors.inkSoft,
          fontSize: 12.5,
        ),
      ),
    );
  }

  static ThemeData dark() {
    final scheme = ColorScheme.fromSeed(
      seedColor: MiuixColors.blue,
      brightness: Brightness.dark,
    );
    return ThemeData(
      colorScheme: scheme,
      useMaterial3: true,
      fontFamily: 'Roboto',
      scaffoldBackgroundColor: const Color(0xFF0D1524),
      appBarTheme: const AppBarTheme(
        backgroundColor: Colors.transparent,
        surfaceTintColor: Colors.transparent,
        elevation: 0,
        scrolledUnderElevation: 0,
        centerTitle: false,
      ),
      cardTheme: CardThemeData(
        color: const Color(0xFF162238),
        surfaceTintColor: Colors.transparent,
        elevation: 0,
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(24),
          side: const BorderSide(color: Color(0xFF24344F)),
        ),
      ),
      inputDecorationTheme: const InputDecorationTheme(
        filled: true,
        fillColor: Color(0xFF162238),
        border: kMiuixInputBorder,
        enabledBorder: kMiuixInputBorder,
        focusedBorder: kMiuixInputBorderFocused,
      ),
      filledButtonTheme: FilledButtonThemeData(
        style: FilledButton.styleFrom(
          backgroundColor: MiuixColors.blue,
          foregroundColor: Colors.white,
          shape: const StadiumBorder(),
        ),
      ),
      dialogTheme: DialogThemeData(
        backgroundColor: const Color(0xFF162238),
        surfaceTintColor: Colors.transparent,
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(28),
        ),
      ),
      progressIndicatorTheme: const ProgressIndicatorThemeData(
        color: MiuixColors.blue,
      ),
    );
  }
}

/// Animated shimmer skeleton block used for loading placeholders.
class MiuixSkeletonBox extends StatefulWidget {
  final double? width;
  final double? height;
  final double radius;

  const MiuixSkeletonBox({
    super.key,
    this.width,
    this.height,
    this.radius = 10,
  });

  @override
  State<MiuixSkeletonBox> createState() => _MiuixSkeletonBoxState();
}

class _MiuixSkeletonBoxState extends State<MiuixSkeletonBox>
    with SingleTickerProviderStateMixin {
  late final AnimationController _controller;

  @override
  void initState() {
    super.initState();
    _controller = AnimationController(
      vsync: this,
      duration: const Duration(milliseconds: 1350),
    )..repeat();
  }

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return AnimatedBuilder(
      animation: _controller,
      builder: (context, _) {
        final t = -1.6 + _controller.value * 3.2;
        return Container(
          width: widget.width,
          height: widget.height,
          decoration: BoxDecoration(
            borderRadius: BorderRadius.circular(widget.radius),
            gradient: LinearGradient(
              begin: Alignment(t, 0),
              end: Alignment(t + 1.0, 0),
              colors: const [
                Color(0xFFE1EBFB),
                Color(0xFFF4F9FF),
                Color(0xFFE1EBFB),
              ],
              stops: const [0.0, 0.5, 1.0],
            ),
          ),
        );
      },
    );
  }
}

class MiuixSkeletonLine extends StatelessWidget {
  final double widthFactor;
  final double height;

  const MiuixSkeletonLine({
    super.key,
    this.widthFactor = 0.7,
    this.height = 11,
  });

  @override
  Widget build(BuildContext context) {
    return FractionallySizedBox(
      widthFactor: widthFactor,
      alignment: Alignment.centerLeft,
      child: MiuixSkeletonBox(height: height, radius: 6),
    );
  }
}

/// Skeleton placeholder for card-style list pages.
class MiuixListSkeleton extends StatelessWidget {
  final int count;
  final EdgeInsetsGeometry padding;
  final bool showStatus;

  const MiuixListSkeleton({
    super.key,
    this.count = 6,
    this.padding = const EdgeInsets.fromLTRB(16, 10, 16, 24),
    this.showStatus = true,
  });

  @override
  Widget build(BuildContext context) {
    return ListView.builder(
      physics: const NeverScrollableScrollPhysics(),
      padding: padding,
      itemCount: count,
      itemBuilder: (context, index) {
        return Container(
          margin: const EdgeInsets.only(bottom: 12),
          padding: const EdgeInsets.all(14),
          decoration: BoxDecoration(
            color: Colors.white.withValues(alpha: 0.78),
            borderRadius: BorderRadius.circular(24),
            border: Border.all(
              color: Colors.white.withValues(alpha: 0.92),
            ),
            boxShadow: [
              BoxShadow(
                color: MiuixColors.blue.withValues(alpha: 0.05),
                blurRadius: 20,
                offset: const Offset(0, 8),
              ),
            ],
          ),
          child: Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              const MiuixSkeletonBox(width: 42, height: 42, radius: 14),
              const SizedBox(width: 12),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Row(
                      children: [
                        const Expanded(
                          child: MiuixSkeletonLine(widthFactor: 0.72, height: 14),
                        ),
                        if (showStatus) ...[
                          const SizedBox(width: 12),
                          SizedBox(
                            width: 58,
                            child: MiuixSkeletonBox(
                              height: 22,
                              radius: 11,
                            ),
                          ),
                        ],
                      ],
                    ),
                    const SizedBox(height: 12),
                    const MiuixSkeletonLine(widthFactor: 0.9, height: 10),
                    const SizedBox(height: 8),
                    const MiuixSkeletonLine(widthFactor: 0.55, height: 10),
                  ],
                ),
              ),
            ],
          ),
        );
      },
    );
  }
}

/// Skeleton placeholder for the system monitor chart page.
class MiuixMonitorSkeleton extends StatelessWidget {
  const MiuixMonitorSkeleton({super.key});

  @override
  Widget build(BuildContext context) {
    return ListView(
      physics: const NeverScrollableScrollPhysics(),
      padding: const EdgeInsets.fromLTRB(16, 6, 16, 24),
      children: [
        const Padding(
          padding: EdgeInsets.only(left: 4, bottom: 14),
          child: SizedBox(
            width: 130,
            child: MiuixSkeletonBox(height: 12, radius: 6),
          ),
        ),
        _chartCard(height: 196, doubleLine: true),
        const SizedBox(height: 14),
        _chartCard(height: 176, doubleLine: true),
        const SizedBox(height: 14),
        _chartCard(height: 176, doubleLine: true),
      ],
    );
  }

  Widget _chartCard({required double height, bool doubleLine = false}) {
    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: Colors.white.withValues(alpha: 0.78),
        borderRadius: BorderRadius.circular(24),
        border: Border.all(color: Colors.white.withValues(alpha: 0.92)),
        boxShadow: [
          BoxShadow(
            color: MiuixColors.blue.withValues(alpha: 0.05),
            blurRadius: 20,
            offset: const Offset(0, 8),
          ),
        ],
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          const SizedBox(
            width: 110,
            child: MiuixSkeletonBox(height: 15, radius: 7),
          ),
          const SizedBox(height: 12),
          Row(
            children: [
              const MiuixSkeletonBox(width: 8, height: 8, radius: 4),
              const SizedBox(width: 6),
              const SizedBox(
                width: 88,
                child: MiuixSkeletonBox(height: 10, radius: 5),
              ),
              const SizedBox(width: 14),
              const MiuixSkeletonBox(width: 8, height: 8, radius: 4),
              const SizedBox(width: 6),
              const SizedBox(
                width: 88,
                child: MiuixSkeletonBox(height: 10, radius: 5),
              ),
            ],
          ),
          const SizedBox(height: 16),
          SizedBox(
            height: height,
            width: double.infinity,
            child: CustomPaint(
              painter: _SkeletonChartPainter(animate: doubleLine),
            ),
          ),
        ],
      ),
    );
  }
}

class _SkeletonChartPainter extends CustomPainter {
  final bool animate;

  _SkeletonChartPainter({required this.animate});

  @override
  void paint(Canvas canvas, Size size) {
    final gridPaint = Paint()
      ..color = const Color(0xFFE7EFFF)
      ..strokeWidth = 1;
    for (var i = 0; i <= 4; i++) {
      final y = size.height * i / 4;
      canvas.drawLine(Offset(0, y), Offset(size.width, y), gridPaint);
    }

    final linePaint = Paint()
      ..color = const Color(0xFFD7E4FA)
      ..style = PaintingStyle.stroke
      ..strokeWidth = 2.4
      ..strokeCap = StrokeCap.round
      ..strokeJoin = StrokeJoin.round;

    final path = Path();
    final points = <Offset>[];
    const segments = 24;
    for (var i = 0; i <= segments; i++) {
      final x = size.width * i / segments;
      final wave = 0.52 +
          0.16 * math.sin(i * 0.55) +
          0.08 * math.cos(i * 1.3) +
          (i > 14 ? 0.04 : 0);
      final y = size.height * (1 - wave.clamp(0.12, 0.9));
      final point = Offset(x, y);
      points.add(point);
      if (i == 0) {
        path.moveTo(point.dx, point.dy);
      } else {
        path.lineTo(point.dx, point.dy);
      }
    }
    canvas.drawPath(path, linePaint);

    final fill = Path.from(path)
      ..lineTo(size.width, size.height)
      ..lineTo(0, size.height)
      ..close();
    final fillPaint = Paint()
      ..shader = LinearGradient(
        begin: Alignment.topCenter,
        end: Alignment.bottomCenter,
        colors: [
          const Color(0xFFDCE8FC).withValues(alpha: 0.55),
          const Color(0xFFDCE8FC).withValues(alpha: 0.0),
        ],
      ).createShader(Offset.zero & size);
    canvas.drawPath(fill, fillPaint);

    if (animate) {
      final secondPaint = Paint()
        ..color = const Color(0xFFE3EDFC)
        ..style = PaintingStyle.stroke
        ..strokeWidth = 2.0
        ..strokeCap = StrokeCap.round;
      final second = Path();
      for (var i = 0; i <= segments; i++) {
        final x = size.width * i / segments;
        final wave = 0.68 + 0.07 * math.sin(i * 0.9 + 1.2);
        final y = size.height * (1 - wave);
        if (i == 0) {
          second.moveTo(x, y);
        } else {
          second.lineTo(x, y);
        }
      }
      canvas.drawPath(second, secondPaint);
    }
  }

  @override
  bool shouldRepaint(_SkeletonChartPainter oldDelegate) =>
      oldDelegate.animate != animate;
}

/// Skeleton placeholder for the dashboard overview page.
class MiuixDashboardSkeleton extends StatelessWidget {
  const MiuixDashboardSkeleton({super.key});

  Container _glassCard({required Widget child, double? height}) {
    return Container(
      height: height,
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: Colors.white.withValues(alpha: 0.78),
        borderRadius: BorderRadius.circular(24),
        border: Border.all(color: Colors.white.withValues(alpha: 0.92)),
        boxShadow: [
          BoxShadow(
            color: MiuixColors.blue.withValues(alpha: 0.05),
            blurRadius: 20,
            offset: const Offset(0, 8),
          ),
        ],
      ),
      child: child,
    );
  }

  Widget _statCard() {
    return _glassCard(
      height: 164,
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          const Row(
            children: [
              MiuixSkeletonBox(width: 28, height: 28, radius: 9),
              SizedBox(width: 8),
              SizedBox(
                width: 46,
                child: MiuixSkeletonBox(height: 10, radius: 5),
              ),
            ],
          ),
          const Spacer(),
          const SizedBox(
            width: 88,
            child: MiuixSkeletonBox(height: 22, radius: 8),
          ),
          const SizedBox(height: 10),
          const MiuixSkeletonLine(widthFactor: 0.86, height: 10),
          const SizedBox(height: 6),
          const MiuixSkeletonLine(widthFactor: 0.58, height: 10),
          const SizedBox(height: 12),
          const MiuixSkeletonBox(height: 7, radius: 4),
        ],
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return ListView(
      physics: const NeverScrollableScrollPhysics(),
      padding: const EdgeInsets.fromLTRB(16, 4, 16, 24),
      children: [
        _glassCard(
          height: 148,
          child: Row(
            children: [
              const MiuixSkeletonBox(width: 56, height: 56, radius: 18),
              const SizedBox(width: 14),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  mainAxisAlignment: MainAxisAlignment.center,
                  children: [
                    const MiuixSkeletonLine(widthFactor: 0.55, height: 17),
                    const SizedBox(height: 12),
                    const MiuixSkeletonLine(widthFactor: 0.86, height: 10),
                    const SizedBox(height: 8),
                    const MiuixSkeletonLine(widthFactor: 0.64, height: 10),
                    const SizedBox(height: 12),
                    const SizedBox(
                      width: 110,
                      child: MiuixSkeletonBox(height: 24, radius: 12),
                    ),
                  ],
                ),
              ),
            ],
          ),
        ),
        const SizedBox(height: 18),
        const SizedBox(
          width: 90,
          child: MiuixSkeletonBox(height: 15, radius: 7),
        ),
        const SizedBox(height: 12),
        Row(
          children: [
            Expanded(child: _statCard()),
            const SizedBox(width: 12),
            Expanded(child: _statCard()),
          ],
        ),
        const SizedBox(height: 12),
        Row(
          children: [
            Expanded(child: _statCard()),
            const SizedBox(width: 12),
            Expanded(child: _statCard()),
          ],
        ),
        const SizedBox(height: 18),
        const SizedBox(
          width: 90,
          child: MiuixSkeletonBox(height: 15, radius: 7),
        ),
        const SizedBox(height: 12),
        _glassCard(
          height: 112,
          child: Row(
            children: [
              for (var i = 0; i < 4; i++)
                Expanded(
                  child: Column(
                    mainAxisAlignment: MainAxisAlignment.center,
                    children: [
                      const MiuixSkeletonBox(width: 34, height: 34, radius: 11),
                      const SizedBox(height: 10),
                      const SizedBox(
                        width: 28,
                        child: MiuixSkeletonBox(height: 16, radius: 6),
                      ),
                      const SizedBox(height: 8),
                      const SizedBox(
                        width: 40,
                        child: MiuixSkeletonBox(height: 9, radius: 5),
                      ),
                    ],
                  ),
                ),
            ],
          ),
        ),
      ],
    );
  }
}

class MiuixInfoRow extends StatelessWidget {
  final String label;
  final String value;
  final bool mono;
  final IconData? icon;

  const MiuixInfoRow({
    super.key,
    required this.label,
    required this.value,
    this.mono = false,
    this.icon,
  });

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 7),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          SizedBox(
            width: 84,
            child: Row(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                if (icon != null) ...[
                  Icon(icon, size: 14, color: MiuixColors.inkSoft),
                  const SizedBox(width: 4),
                ],
                Expanded(
                  child: Text(
                    label,
                    style: const TextStyle(
                      color: MiuixColors.inkSoft,
                      fontSize: 12.5,
                    ),
                  ),
                ),
              ],
            ),
          ),
          Expanded(
            child: SelectableText(
              value,
              style: TextStyle(
                color: MiuixColors.ink,
                fontSize: mono ? 12 : 13,
                fontFamily: mono ? 'monospace' : null,
                fontWeight: FontWeight.w500,
                height: 1.35,
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class MiuixLogPanel extends StatelessWidget {
  final String text;
  final double maxHeight;

  const MiuixLogPanel({
    super.key,
    required this.text,
    this.maxHeight = 420,
  });

  @override
  Widget build(BuildContext context) {
    return Container(
      width: double.infinity,
      constraints: BoxConstraints(maxHeight: maxHeight, minHeight: 80),
      padding: const EdgeInsets.all(12),
      decoration: BoxDecoration(
        color: const Color(0xFF141E30),
        borderRadius: BorderRadius.circular(16),
        border: Border.all(color: const Color(0xFF25344F)),
      ),
      child: SingleChildScrollView(
        child: SelectableText(
          text.isEmpty ? '暂无日志' : text,
          style: const TextStyle(
            fontFamily: 'monospace',
            fontSize: 11.5,
            height: 1.45,
            color: Color(0xFFCFE0FF),
          ),
        ),
      ),
    );
  }
}

class MiuixLogSkeleton extends StatelessWidget {
  final int lines;

  const MiuixLogSkeleton({super.key, this.lines = 8});

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.all(14),
      decoration: BoxDecoration(
        color: Colors.white.withValues(alpha: 0.6),
        borderRadius: BorderRadius.circular(16),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          for (var i = 0; i < lines; i++) ...[
            if (i > 0) const SizedBox(height: 10),
            MiuixSkeletonLine(
              widthFactor: i % 3 == 0 ? 0.9 : (i % 3 == 1 ? 0.7 : 0.55),
              height: 10,
            ),
          ],
        ],
      ),
    );
  }
}
