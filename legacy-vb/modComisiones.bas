Attribute VB_Name = "modComisiones"
'==============================================================
' Sistema de Ahorros v3.2 - Modulo de comisiones
' Autor: (desconocido)        Fecha: 14/06/2004
' Calcula la comision mensual de mantenimiento de una cuenta.
' NO TOCAR: lo usa el cierre de mes.
'==============================================================
Option Explicit

Public Const COM_MANT_BASE As Currency = 5
Public Const SALDO_EXONERA As Currency = 500
Public Const COSTO_OPE_VENT As Currency = 1.5
Public Const OPE_LIBRES As Integer = 3

' sTipo      : tipo de cuenta (AHO, AHP, CTS)
' cSaldoProm : saldo promedio del mes
' iOpeVent   : operaciones hechas en ventanilla en el mes
' sEstado    : ACT / INA
Public Function CalcComMant(ByVal sTipo As String, ByVal cSaldoProm As Currency, _
                            ByVal iOpeVent As Integer, ByVal sEstado As String) As Currency
    Dim cCom As Currency
    Dim cTope As Currency
    Dim iExtra As Integer

    On Error GoTo ErrHandler

    ' cuentas inactivas no pagan
    If sEstado = "INA" Then
        CalcComMant = 0
        Exit Function
    End If

    Select Case UCase$(Trim$(sTipo))
        Case "AHO"
            If cSaldoProm >= SALDO_EXONERA Then
                cCom = 0
            Else
                cCom = COM_MANT_BASE
            End If
        Case "AHP"
            cCom = COM_MANT_BASE / 2
        Case "CTS"
            cCom = 0
        Case Else
            cCom = COM_MANT_BASE
    End Select

    ' operaciones en ventanilla por encima de las libres
    iExtra = iOpeVent - OPE_LIBRES
    If iExtra > 0 Then
        cCom = cCom + iExtra * COSTO_OPE_VENT
    End If

    ' tope: la comision no puede pasar del 10% del saldo promedio
    cTope = cSaldoProm * 0.1
    If cCom > cTope Then
        cCom = cTope
    End If

    CalcComMant = Round(cCom, 2)
    Exit Function

ErrHandler:
    CalcComMant = 0
End Function
